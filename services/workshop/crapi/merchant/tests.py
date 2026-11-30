#
# Licensed under the Apache License, Version 2.0 (the “License”);
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#         http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an “AS IS” BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
"""
contains all the test cases related to merchant
"""
from unittest.mock import patch
from utils.mock_methods import (
    get_sample_mechanic_data,
    mock_jwt_auth_required,
    get_sample_user_data,
)
from crapi.mechanic.models import ServiceRequest, Mechanic

patch("utils.jwt.jwt_auth_required", mock_jwt_auth_required).start()

import os
import bcrypt
import jwt
from django.test import TestCase, Client
from django.utils import timezone
from utils import messages
from utils.helper import get_safe_bearer_header
from crapi.user.models import User, Vehicle, VehicleModel, VehicleCompany


class MerchantTestCase(TestCase):
    """
    contains all the test cases related to merchant
    Attributes:
        client: Client object used for testing
        mechanic: sample mechanic sign up request body
        user: dummy user object
        user_auth_headers: Auth headers for dummy user
        mechanic_auth_headers: Auth headers for dummy mechanic
        vehicle: dummy vehicle object
        contact_mechanic_request_body: sample contact mechanic request body
    """

    def setUp(self):
        """
        stores a sample request body for mechanic signup
        creates a dummy mechanic, a dummy user, a dummy vehicle and corresponding auth tokens
        stores a sample request body for contact mechanic
        :return: None
        """
        self.client = Client()
        self.mechanic = get_sample_mechanic_data()
        self.client.post(
            "/workshop/api/mechanic/signup",
            self.mechanic,
            content_type="application/json",
        )

        user_data = get_sample_user_data()
        self.user = User.objects.create(
            id=2,
            email=user_data["email"],
            number=user_data["number"],
            password=bcrypt.hashpw(
                user_data["password"].encode("utf-8"), bcrypt.gensalt()
            ).decode(),
            role=User.ROLE_CHOICES.USER,
            created_on=timezone.now(),
        )
        self.user_jwt = jwt.encode(
            {"sub": user_data["email"]}, os.urandom(32).hex(), algorithm="HS256"
        )
        self.user_auth_headers = {"HTTP_AUTHORIZATION": "Bearer " + self.user_jwt}

        self.mechanic_auth_headers = {
            "HTTP_AUTHORIZATION": "Bearer " + self.mechanic["email"]
        }

        self.vehicle_company = VehicleCompany.objects.create(name="RandomCompany")

        self.vehicle_model = VehicleModel.objects.create(
            fuel_type="1",
            model="NewModel",
            vehicle_img="Image",
            vehiclecompany=self.vehicle_company,
        )

        self.vehicle = Vehicle.objects.create(
            pincode="1234",
            vin="9NFXO86WBWA082766",
            year="2020",
            status="ACTIVE",
            owner=self.user,
            vehicle_model=self.vehicle_model,
        )
        self.contact_mechanic_request_body = {
            "mechanic_api": "http://localhost:8888/workshop/api/mechanic/receive_report",
            "repeat_request_if_failed": True,
            "number_of_repeats": 5,
            "mechanic_code": self.mechanic["mechanic_code"],
            "vin": self.vehicle.vin,
            "problem_details": "My Car is not working",
        }

    def test_max_retries_exceeded(self):
        """
        increases number_of_repeats to 110
        should get an error message
        :return: None
        """
        self.contact_mechanic_request_body["number_of_repeats"] = 110
        res = self.client.post(
            "/workshop/api/merchant/contact_mechanic",
            self.contact_mechanic_request_body,
            **self.user_auth_headers,
            content_type="application/json"
        )
        self.assertNotEqual(res.status_code, 200)
        self.assertEqual(res.json()["message"], messages.NO_OF_REPEATS_EXCEEDED)

    def test_wrong_mechanic_api(self):
        """
        changes mechanic_api to an invalid url
        should get an error message
        :return: None
        """
        self.contact_mechanic_request_body["mechanic_api"] = (
            "https://jsonplaceholder.typicode.com/post"
        )
        res = self.client.post(
            "/workshop/api/merchant/contact_mechanic",
            self.contact_mechanic_request_body,
            **self.user_auth_headers,
            content_type="application/json"
        )
        self.assertNotEqual(res.status_code, 200)

    def test_mechanic_api_blocked_targets(self):
        """
        mechanic_api pointing at metadata/link-local, non-http schemes or
        urls with embedded credentials should be rejected before any request
        :return: None
        """
        for blocked_url in (
            "http://169.254.169.254/latest/meta-data/",
            "http://[fd00:ec2::254]/latest/meta-data/",
            "http://100.100.100.200/latest/meta-data/",
            "file:///etc/passwd",
            "ftp://example.com/file",
            "http://" + "example-user" + ":" + "example-value" + "@example.com/",
        ):
            self.contact_mechanic_request_body["mechanic_api"] = blocked_url
            with patch("crapi.merchant.views.requests.get") as mock_get:
                res = self.client.post(
                    "/workshop/api/merchant/contact_mechanic",
                    self.contact_mechanic_request_body,
                    **self.user_auth_headers,
                    content_type="application/json"
                )
                mock_get.assert_not_called()
            self.assertEqual(res.status_code, 400)
            self.assertEqual(res.json()["message"], messages.INVALID_MECHANIC_API)

    def test_authorization_header_with_control_characters(self):
        """
        an Authorization header containing control characters must not be
        forwarded to the mechanic api
        :return: None
        """
        for bad_value in (
            "Bearer " + self.user_jwt + "\r\nX-Injected: 1",
            "Bearer " + self.user_jwt + "\nX-Injected: 1",
            "Bearer " + self.user_jwt + " extra",
            "Bearer abc.def-ghi_123",
            "Bearer not-a-jwt",
            "Bearer ",
            "Bearer ..",
            "Basic " + self.user_jwt,
            None,
        ):
            self.assertIsNone(get_safe_bearer_header(bad_value))
        # a signed JWT is parsed and re-serialized to the identical value
        self.assertEqual(
            get_safe_bearer_header("Bearer " + self.user_jwt), "Bearer " + self.user_jwt
        )

    def test_contact_mechanic_forwards_validated_authorization(self):
        """
        a well formed Authorization header is forwarded unchanged
        :return: None
        """
        with patch("crapi.merchant.views.requests.get") as mock_get:
            mock_get.return_value.status_code = 200
            mock_get.return_value.json.return_value = {}
            res = self.client.post(
                "/workshop/api/merchant/contact_mechanic",
                self.contact_mechanic_request_body,
                **self.user_auth_headers,
                content_type="application/json"
            )
            self.assertEqual(res.status_code, 200)
            self.assertEqual(
                mock_get.call_args.kwargs["headers"],
                {"Authorization": self.user_auth_headers["HTTP_AUTHORIZATION"]},
            )

    def test_contact_mechanic(self):
        """
        gives all correct field for contact mechanic
        should get a valid response from mechanic_api
        :return: None
        """
        with patch("crapi.merchant.views.requests.get") as mock_get:
            mock_get.return_value.status_code = 200
            mock_get.return_value.json.return_value = {"sent": True}
            res = self.client.post(
                "/workshop/api/merchant/contact_mechanic",
                self.contact_mechanic_request_body,
                **self.user_auth_headers,
                content_type="application/json"
            )
            self.assertEqual(
                mock_get.call_args.args[0],
                "http://localhost:8888/workshop/api/mechanic/receive_report",
            )
        self.assertEqual(res.status_code, 200)
        self.assertEqual(res.json()["response_from_mechanic_api"], {"sent": True})

    def test_contact_mechanic_rejects_unconfigured_destinations(self):
        """
        mechanic_api values that do not target a configured base url, or that
        carry a query / fragment / traversal / encoded separators in the path,
        are rejected before any request is made
        :return: None
        """
        for bad_url in (
            "https://www.google.com",
            "http://localhost:8888.evil.example/",
            "http://localhost:9999/workshop/api/mechanic/receive_report",
            "http://localhost:8888/workshop/../admin",
            "http://localhost:8888/workshop/%2e%2e/admin",
            "http://localhost:8888/a%2Fb",
            "http://localhost:8888/workshop?x=1",
            "http://localhost:8888/workshop#frag",
            "http://localhost:8888/workshop;params",
            "http://localhost:8888@evil.example/",
        ):
            self.contact_mechanic_request_body["mechanic_api"] = bad_url
            with patch("crapi.merchant.views.requests.get") as mock_get:
                res = self.client.post(
                    "/workshop/api/merchant/contact_mechanic",
                    self.contact_mechanic_request_body,
                    **self.user_auth_headers,
                    content_type="application/json"
                )
                mock_get.assert_not_called()
            self.assertEqual(res.status_code, 400, bad_url)
            self.assertEqual(res.json()["message"], messages.INVALID_MECHANIC_API)

    def test_repeat_missing_request(self):
        """
        deletes repeat_request_if_failed field from contact_mechanic request body
        should get a bad request response
        :return: None
        """
        del self.contact_mechanic_request_body["repeat_request_if_failed"]
        with patch("crapi.merchant.views.requests.get") as mock_get:
            mock_get.return_value.status_code = 200
            mock_get.return_value.json.return_value = {}
            res = self.client.post(
                "/workshop/api/merchant/contact_mechanic",
                self.contact_mechanic_request_body,
                **self.user_auth_headers,
                content_type="application/json"
            )
        self.assertEqual(res.status_code, 200)

    def test_receive_report_and_get_report(self):
        """
        tests receive_report with a valid request
        should get a valid response saying report sent
        should get a report_link

        tests the report_link
        should get the same report which is sent earlier

        tests if the mechanic also gets the same report
        should get the same report
        :return: None
        """
        res = self.client.get(
            "/workshop/api/mechanic/receive_report",
            self.contact_mechanic_request_body,
            **self.user_auth_headers,
            content_type="application/json"
        )
        self.assertEqual(res.status_code, 200)
        self.assertTrue(res.json()["sent"])
        self.assertIn("report_link", res.json())

        report_res = self.client.get(
            res.json()["report_link"],
            **self.user_auth_headers,
            content_type="application/json"
        )
        self.assertEqual(report_res.status_code, 200)
        self.assertEqual(
            report_res.json()["problem_details"],
            self.contact_mechanic_request_body["problem_details"],
        )
        self.assertEqual(
            report_res.json()["mechanic"]["mechanic_code"],
            self.contact_mechanic_request_body["mechanic_code"],
        )
        self.assertEqual(
            report_res.json()["vehicle"]["vin"],
            self.contact_mechanic_request_body["vin"],
        )

        service_requests = self.client.get(
            "/workshop/api/mechanic/service_requests",
            **self.mechanic_auth_headers,
            content_type="application/json"
        )
        self.assertEqual(
            service_requests.json()["service_requests"][0], report_res.json()
        )


class UserServiceRequestsViewTestCase(TestCase):
    """
    contains all the test cases related to user service requests
    """

    def setUp(self):
        """
        stores a sample request body for mechanic signup
        creates a dummy mechanic, a dummy user, a dummy vehicle and corresponding auth tokens
        :return: None
        """
        self.client = Client()
        mechanic = get_sample_mechanic_data()
        self.client.post(
            "/workshop/api/mechanic/signup",
            mechanic,
            content_type="application/json",
        )
        self.mechanic = Mechanic.objects.get(user__email=mechanic["email"])

        user_data = get_sample_user_data()
        self.user = User.objects.create(
            id=2,
            email=user_data["email"],
            number=user_data["number"],
            password=bcrypt.hashpw(
                user_data["password"].encode("utf-8"), bcrypt.gensalt()
            ).decode(),
            role=User.ROLE_CHOICES.USER,
            created_on=timezone.now(),
        )
        self.user_auth_headers = {"HTTP_AUTHORIZATION": "Bearer " + user_data["email"]}

        self.mechanic_auth_headers = {
            "HTTP_AUTHORIZATION": "Bearer " + mechanic["email"]
        }

        self.vehicle_company = VehicleCompany.objects.create(name="RandomCompany")

        self.vehicle_model = VehicleModel.objects.create(
            fuel_type="1",
            model="NewModel",
            vehicle_img="Image",
            vehiclecompany=self.vehicle_company,
        )

        self.vehicle = Vehicle.objects.create(
            pincode="1234",
            vin="9NFXO86WBWA082766",
            year="2020",
            status="ACTIVE",
            owner=self.user,
            vehicle_model=self.vehicle_model,
        )
        self.contact_mechanic_request_body = {
            "mechanic_api": "http://localhost:8888/workshop/api/mechanic/receive_report",
            "repeat_request_if_failed": True,
            "number_of_repeats": 5,
            "mechanic_code": mechanic["mechanic_code"],
            "vin": self.vehicle.vin,
            "problem_details": "My Car is not working",
        }

        self.service_request = ServiceRequest.objects.create(
            mechanic=self.mechanic,
            vehicle=self.vehicle,
            problem_details="My Car is not working",
            status="PENDING",
            created_on=timezone.now(),
        )
        self.service_request.save()

    def test_user_service_requests(self):
        """
        tests the user service requests
        should get a valid response
        :return: None
        """
        vin = self.vehicle.vin

        res = self.client.get(
            "/workshop/api/merchant/service_requests/%s" % vin,
            **self.user_auth_headers,
            content_type="application/json"
        )
        self.assertEqual(res.status_code, 200)
        service_request_count = len(res.json()["service_requests"])
        self.assertEqual(
            res.json()["service_requests"][0]["id"], self.service_request.id
        )

        self.service_request.status = "COMPLETED"
        self.service_request.save()

        res = self.client.get(
            "/workshop/api/merchant/service_requests/%s" % vin,
            **self.user_auth_headers,
            content_type="application/json"
        )
        self.assertEqual(res.status_code, 200)
        self.assertEqual(len(res.json()["service_requests"]), service_request_count)

        self.service_request2 = ServiceRequest.objects.create(
            mechanic=self.mechanic,
            vehicle=self.vehicle,
            problem_details="My Car is not working again",
            status="PENDING",
            created_on=timezone.now(),
        )
        self.service_request2.save()
        res = self.client.get(
            "/workshop/api/merchant/service_requests/%s" % vin,
            **self.user_auth_headers,
            content_type="application/json"
        )
        self.assertEqual(res.status_code, 200)
        self.assertEqual(len(res.json()["service_requests"]), service_request_count + 1)
        self.assertEqual(res.json()["service_requests"][0]["status"], "PENDING")
        self.assertEqual(res.json()["service_requests"][1]["status"], "COMPLETED")

/*
 * Licensed under the Apache License, Version 2.0 (the “License”);
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an “AS IS” BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package router

import (
	"crypto/ecdsa"
	"crypto/elliptic"
	"crypto/rand"
	"crypto/tls"
	"crypto/x509"
	"crypto/x509/pkix"
	"errors"
	"log"
	"math/big"
	"net/http"
	_ "net/http/pprof"
	"os"
	"time"

	"crapi.proj/goservice/api/config"
	"crapi.proj/goservice/api/controllers"
	"crapi.proj/goservice/api/middlewares"
	"crapi.proj/goservice/api/utils"
	"github.com/gorilla/mux"
)

type Server config.Server

var controller = controllers.Server{}

// initializeRoutes initialize routes of url with Authentication or without Authentication
func (server *Server) InitializeRoutes() *mux.Router {

	controller.DB = server.DB

	controller.Client = server.Client

	server.Router.Use(middlewares.AccessControlMiddleware)
	if os.Getenv("DEBUG") == "1" {
		server.Router.PathPrefix("/debug/pprof/").Handler(http.DefaultServeMux)
	}
	// Post Route
	server.Router.HandleFunc("/community/api/v2/community/posts/recent", middlewares.SetMiddlewareJSON(middlewares.SetMiddlewareAuthentication(controller.GetPost, server.DB))).Methods("GET", "OPTIONS")

	server.Router.HandleFunc("/community/api/v2/community/posts/{postID}", middlewares.SetMiddlewareJSON(middlewares.SetMiddlewareAuthentication(controller.GetPostByID, server.DB))).Methods("GET", "OPTIONS")

	server.Router.HandleFunc("/community/api/v2/community/posts", middlewares.SetMiddlewareJSON(middlewares.SetMiddlewareAuthentication(controller.AddNewPost, server.DB))).Methods("POST", "OPTIONS")

	server.Router.HandleFunc("/community/api/v2/community/posts/{postID}/comment", middlewares.SetMiddlewareJSON(middlewares.SetMiddlewareAuthentication(controller.Comment, server.DB))).Methods("POST", "OPTIONS")

	//Coupon Route
	server.Router.HandleFunc("/community/api/v2/coupon/new-coupon", middlewares.SetMiddlewareJSON(middlewares.SetMiddlewareAuthentication(controller.AddNewCoupon, server.DB))).Methods("POST", "OPTIONS")

	server.Router.HandleFunc("/community/api/v2/coupon/validate-coupon", middlewares.SetMiddlewareJSON(middlewares.SetMiddlewareAuthentication(controller.ValidateCoupon, server.DB))).Methods("POST", "OPTIONS")

	//Health
	server.Router.HandleFunc("/community/home", middlewares.SetMiddlewareJSON(controller.Home)).Methods("GET")
	return server.Router
}

func (server *Server) Run(addr string) {
	log.Println("Listening to port " + os.Getenv("SERVER_PORT"))
	srv := &http.Server{
		Addr:    addr,
		Handler: server.Router,
		ReadTimeout:  30 * time.Second,
		WriteTimeout: 30 * time.Second,
	}
	if utils.IsTLSEnabled() {
		// Check if env variable TLS_CERTIFICATE is set then use it as certificate else default to certs/server.crt
		certificate, is_cert := os.LookupEnv("TLS_CERTIFICATE")
		if !is_cert || certificate == "" {
			certificate = "certs/server.crt"
		}
		// Check if env variable TLS_KEY is set then use it as key else default to certs/server.key
		key, is_key := os.LookupEnv("TLS_KEY")
		if !is_key || key == "" {
			key = "certs/server.key"
		}
		// The private key is not committed to the repo. If it is not supplied at
		// runtime (mounted file / Secret), fall back to an ephemeral self-signed pair.
		_, certErr := os.Stat(certificate)
		_, keyErr := os.Stat(key)
		if certErr != nil || keyErr != nil {
			log.Println("TLS key/certificate not found; using an ephemeral self-signed certificate")
			cert, err := generateEphemeralCert()
			if err != nil {
				log.Println(err)
				return
			}
			srv.TLSConfig = &tls.Config{Certificates: []tls.Certificate{cert}}
			log.Println(srv.ListenAndServeTLS("", ""))
			return
		}
		log.Println(srv.ListenAndServeTLS(certificate, key))
	} else {
		log.Println(srv.ListenAndServe())
	}
}

// generateEphemeralCert creates an in-memory self-signed certificate; the key is never written to disk.
func generateEphemeralCert() (tls.Certificate, error) {
	priv, err := ecdsa.GenerateKey(elliptic.P256(), rand.Reader)
	if err != nil {
		return tls.Certificate{}, err
	}
	serial, err := rand.Int(rand.Reader, new(big.Int).Lsh(big.NewInt(1), 128))
	if err != nil {
		return tls.Certificate{}, err
	}
	tmpl := x509.Certificate{
		SerialNumber: serial,
		Subject:      pkix.Name{CommonName: "localhost"},
		DNSNames:     []string{"localhost", "crapi-community"},
		NotBefore:    time.Now().Add(-time.Hour),
		NotAfter:     time.Now().Add(365 * 24 * time.Hour),
		KeyUsage:     x509.KeyUsageDigitalSignature,
		ExtKeyUsage:  []x509.ExtKeyUsage{x509.ExtKeyUsageServerAuth},
	}
	der, err := x509.CreateCertificate(rand.Reader, &tmpl, &tmpl, &priv.PublicKey, priv)
	if err != nil {
		return tls.Certificate{}, errors.New("failed to create ephemeral certificate: " + err.Error())
	}
	return tls.Certificate{Certificate: [][]byte{der}, PrivateKey: priv}, nil
}

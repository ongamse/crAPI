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

package com.crapi.utils;

import com.crapi.constant.UserMessage;
import com.crapi.entity.ProfileVideo;
import com.crapi.entity.User;
import com.crapi.entity.VehicleDetails;
import com.crapi.enums.ERole;
import com.crapi.exception.CRAPIExceptionHandler;
import com.crapi.repository.ProfileVideoRepository;
import com.crapi.repository.VehicleDetailsRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Central object-level authorization for resources addressed by a client supplied identifier.
 *
 * <p>Every lookup takes the authenticated principal (the {@link User} resolved from the verified
 * token, never request data). The authorization decision is made before any repository call: a
 * missing principal or identifier yields no result, owner lookups are constrained to the
 * principal's id, and the unscoped administrative lookup is only reachable after an explicit role
 * check.
 */
@Component
public class ResourceAccessGuard {

  private final ProfileVideoRepository profileVideoRepository;
  private final VehicleDetailsRepository vehicleDetailsRepository;

  public ResourceAccessGuard(
      ProfileVideoRepository profileVideoRepository,
      VehicleDetailsRepository vehicleDetailsRepository) {
    this.profileVideoRepository = profileVideoRepository;
    this.vehicleDetailsRepository = vehicleDetailsRepository;
  }

  /**
   * @param principal authenticated user
   * @return true only when the principal holds the admin role
   */
  public boolean isAdmin(User principal) {
    return principal != null && ERole.ROLE_ADMIN.equals(principal.getRole());
  }

  /**
   * @param principal authenticated user
   * @throws CRAPIExceptionHandler (403) unless the principal is an admin
   */
  public User requireAdmin(User principal) {
    if (!isAdmin(principal)) {
      throw new CRAPIExceptionHandler(UserMessage.THIS_IS_ADMIN_FUNCTION, 403);
    }
    return principal;
  }

  /**
   * @param principal authenticated user
   * @param videoId requested video id
   * @return the video only when it belongs to the principal, otherwise empty
   */
  public Optional<ProfileVideo> findVideoOwnedBy(User principal, Long videoId) {
    if (principal == null || principal.getId() == null || videoId == null) {
      return Optional.empty();
    }
    ProfileVideo video = profileVideoRepository.findByIdAndUser_id(videoId, principal.getId());
    // Defense in depth: re-verify the loaded entity's owner against the principal, fail closed.
    if (video == null
        || video.getUser() == null
        || !principal.getId().equals(video.getUser().getId())) {
      return Optional.empty();
    }
    return Optional.of(video);
  }

  /**
   * @param principal authenticated user
   * @param carId requested vehicle uuid
   * @return the vehicle only when it is owned by the principal, otherwise empty
   */
  public Optional<VehicleDetails> findVehicleOwnedBy(User principal, UUID carId) {
    if (principal == null || principal.getId() == null || carId == null) {
      return Optional.empty();
    }
    VehicleDetails vehicle =
        vehicleDetailsRepository.findByUuidAndOwner_id(carId, principal.getId());
    // Defense in depth: re-verify the loaded entity's owner against the principal, fail closed.
    if (vehicle == null
        || vehicle.getOwner() == null
        || !principal.getId().equals(vehicle.getOwner().getId())) {
      return Optional.empty();
    }
    return Optional.of(vehicle);
  }

  /**
   * Administrative lookup of any user's video. The role guard runs immediately before the
   * admin-only repository query.
   *
   * @param principal authenticated user, must be an admin
   * @param videoId requested video id
   * @return the video when present
   * @throws CRAPIExceptionHandler (403) when the principal is not an admin
   */
  public Optional<ProfileVideo> findVideoAsAdmin(User principal, Long videoId) {
    User admin = requireAdmin(principal);
    if (admin.getId() == null || videoId == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(profileVideoRepository.findAdminVideoById(videoId));
  }
}

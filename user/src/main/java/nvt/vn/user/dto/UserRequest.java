package nvt.vn.user.dto;

import lombok.Data;
import nvt.vn.user.model.UserRole;

@Data
public class UserRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private UserRole role;
    private AddressDTO address;
}

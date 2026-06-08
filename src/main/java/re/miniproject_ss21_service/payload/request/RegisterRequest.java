package re.miniproject_ss21_service.payload.request;

import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;

@Data
public class RegisterRequest {
    @NotBlank
    private String username;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    // optional roles: ["ADMIN","DOCTOR","PATIENT"]
    private Set<String> roles;
}


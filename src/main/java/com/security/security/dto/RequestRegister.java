    package com.security.security.dto;

    import com.security.security.model.Role;
    import jakarta.persistence.Column;
    import jakarta.persistence.EnumType;
    import jakarta.persistence.Enumerated;
    import jakarta.validation.constraints.NotBlank;
    import jakarta.validation.constraints.Size;
    import lombok.Getter;
    import lombok.Setter;

    @Getter
    @Setter

    public class RequestRegister {
        @NotBlank(message = "Full name is required")
        private String fullName;

        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Password is required")
        private String password;

        private Role role;
    }

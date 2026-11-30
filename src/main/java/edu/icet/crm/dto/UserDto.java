package edu.icet.crm.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@ToString
@Getter
@Setter
public class UserDto {
    private String userId;
    private String userName;
    @ToString.Exclude
    private String password;
    private String role;

    public UserDto(String userId, String userName) {
        this.userId = userId;
        this.userName = userName;
    }
}

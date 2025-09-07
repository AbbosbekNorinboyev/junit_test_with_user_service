package uz.pdp.mock;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@Builder
public class User {
    private Integer id;
    private String username;
    private String email;
    private String password;
}

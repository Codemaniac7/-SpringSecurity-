package fast.campus.authservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EncryptService {
    private final PasswordEncoder passwordEncoder;

    public String encrypt(String password) {return passwordEncoder.encode(password);}

    public boolean matches(String source, String target) { return  passwordEncoder.matches(source,target);}
}

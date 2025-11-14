package fast.campus.authservice.repository.auth;

import fast.campus.authservice.domain.User;
import fast.campus.authservice.entity.otp.OtpEntity;
import fast.campus.authservice.entity.user.UserEntity;
import fast.campus.authservice.repository.otp.OtpJpaRepository;
import fast.campus.authservice.repository.user.UserJpaRepository;
import fast.campus.authservice.util.OtpCodeUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.atMostOnce;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class AuthRepositoryTest {
    @Mock
    OtpJpaRepository  otpJpaRepository;
    @Mock
    UserJpaRepository userJpaRepository;

    AuthRepository sut;

    private String userId = "danny.kim";
    private String password = "12345";

    @BeforeEach
    public void setup(){
        sut = new AuthRepository(otpJpaRepository,userJpaRepository);
    }

    @Test
    @DisplayName("동일한 사용자 ID로 사용자를 등록할 수 없다.")
    public void test1() {
        // given
        UserEntity userEntity = new UserEntity(userId, password);
        given(userJpaRepository.findUserEntityByUserId(userId))
                .willReturn(Optional.of(userEntity));

        // when & then
        Assertions.assertThrows(RuntimeException.class, () -> {
            sut.createNewUser(userEntity.toDomain());
        });
    }

    @Test
    @DisplayName("사용자를 등록할 수 있다.")
    public void test2() {
        // given
        given(userJpaRepository.findUserEntityByUserId(userId))
                .willReturn(Optional.empty());

        User user = new User(userId, password);
        given(userJpaRepository.save(any()))
                .willReturn(user.toEntity());

        // when
        User result = sut.createNewUser(user);

        // then
        verify(userJpaRepository, atMostOnce()).save(user.toEntity());
        Assertions.assertEquals(result.getUserId(), userId);
        Assertions.assertEquals(result.getPassword(), password);
    }

    @Test
    @DisplayName("사용자가 존재하면 OTP 값을 업데이트한다.")
    public void test3() {
        // given
        String userId = "danny.kim";
        String otp = OtpCodeUtil.generateOtpCode();
        OtpEntity otpEntity = new OtpEntity();
        given(otpJpaRepository.findOtpEntityByUserId(userId))
                .willReturn(Optional.of(otpEntity));

        // when
        sut.upsertOtp(userId, otp);

        // then
        Assertions.assertEquals(otp, otpEntity.getOtpCode());
    }

    @Test
    @DisplayName("사용자가 존재하지 않으면 새로운 OTP를 생성한다.")
    public void test4() {
        // given
        String userId = "danny.kim";
        String otp = OtpCodeUtil.generateOtpCode();
        OtpEntity otpEntity = new OtpEntity();
        given(otpJpaRepository.findOtpEntityByUserId(userId))
                .willReturn(Optional.of(otpEntity));

        // when
        sut.upsertOtp(userId, otp);

        // then
        verify(otpJpaRepository, atMostOnce()).save(any());
    }
}
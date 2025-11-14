package fast.campus.authservice.annotation;

import fast.campus.authservice.service.EncryptService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.lang.reflect.Modifier;
import java.util.Arrays;

@Aspect
@Component
@RequiredArgsConstructor
public class PasswordEncryptionAspect {
    private final EncryptService encryptService;

    @Around("execution(* fast.campus.authservice.controller..*.*(..))")
    public Object passwordEncryption(ProceedingJoinPoint joinPoint) throws Throwable {
        Arrays.stream(joinPoint.getArgs())
                .forEach(this::fieldEncryption);
        return joinPoint.proceed();
    }

    private void fieldEncryption(Object object) {
        if(ObjectUtils.isEmpty(object)){
            return;
        }

        FieldUtils.getAllFieldsList(object.getClass()).stream()
                .filter(field -> !(Modifier.isFinal(field.getModifiers()) && Modifier.isStatic(field.getModifiers())))
                .forEach(field -> {
                    try {
                        boolean encryptionTarget = field.isAnnotationPresent(PasswordEncryption.class);
                        if(!encryptionTarget){
                            return;
                        }

                        Object encryptionField = FieldUtils.readField(field, object, true);
                        if(!(encryptionField instanceof String)){
                            return;
                        }

                        String encrypted = encryptService.encrypt((String) encryptionField);
                        FieldUtils.writeField(field, object, encrypted);

                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
    }
}

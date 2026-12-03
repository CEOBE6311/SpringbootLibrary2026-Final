package com.library.aspect;

import com.library.common.SessionUser;
import com.library.config.AuthInterceptor;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.entity.OperationLog;
import com.library.repository.OperationLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.stream.Collectors;

@Aspect
@Component
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);

    private final OperationLogRepository operationLogRepository;

    public OperationLogAspect(OperationLogRepository operationLogRepository) {
        this.operationLogRepository = operationLogRepository;
    }

    @Around("execution(* com.library.controller..*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        boolean success = true;
        String error = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            success = false;
            error = e.getMessage();
            throw e;
        } finally {
            try {
                saveLog(joinPoint, success, error, System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.warn("操作日志写入失败", e);
            }
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, boolean success, String error, long duration) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        HttpSession session = request.getSession(false);
        SessionUser user = session == null ? null : (SessionUser) session.getAttribute(AuthInterceptor.LOGIN_USER);

        OperationLog entity = new OperationLog();
        entity.setUserId(user == null ? null : user.id());
        entity.setUserName(user == null ? null : user.name());
        entity.setAction(joinPoint.getSignature().toShortString());
        entity.setMethod(request.getMethod());
        entity.setUri(request.getRequestURI());
        entity.setParams(describe(joinPoint.getArgs()));
        entity.setIp(clientIp(request));
        entity.setSuccess(success);
        entity.setErrorMessage(error == null ? null : error.substring(0, Math.min(500, error.length())));
        entity.setDurationMs(duration);
        operationLogRepository.save(entity);
    }

    private static String describe(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        String value = Arrays.stream(args).map(OperationLogAspect::describeArg)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(", "));
        return value.substring(0, Math.min(1000, value.length()));
    }

    private static String describeArg(Object arg) {
        if (arg == null) {
            return "";
        }
        if (arg instanceof LoginRequest login) {
            return "LoginRequest[name=" + login.name() + "]";
        }
        if (arg instanceof RegisterRequest register) {
            return "RegisterRequest[name=" + register.name() + ",role=" + register.role() + "]";
        }
        if (arg instanceof MultipartFile file) {
            return "MultipartFile[" + file.getOriginalFilename() + "]";
        }
        if (arg instanceof MultipartFile[] files) {
            return "MultipartFile[" + files.length + "]";
        }
        if (arg instanceof HttpServletRequest || arg instanceof jakarta.servlet.http.HttpServletResponse) {
            return "";
        }
        String text = arg.toString();
        return text.length() > 200 ? text.substring(0, 200) : text;
    }

    private static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

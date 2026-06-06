package com.dongyang.assetmanager.aspect;

import com.dongyang.assetmanager.entity.AuditLog;
import com.dongyang.assetmanager.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

// ===== AOP(관점 지향 프로그래밍) 핵심 클래스 =====
// "모든 서비스 메서드에 공통으로 적용되는 부가 기능(로깅·감사)"을
// 비즈니스 코드에서 분리해 이 한 곳에 모았습니다. 이것이 AOP의 목적(횡단 관심사 분리)입니다.
//
// @Aspect    : 이 클래스가 AOP 기능을 정의하는 "관점(Aspect)" 클래스임을 표시.
// @Component : 스프링 빈으로 등록해 AOP가 동작하도록 함.
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    // 주의: 감사 로그를 "리포지토리에 직접" 저장합니다.
    //       만약 AuditLogService(서비스)를 통해 저장하면, 그 서비스 메서드도 아래 포인트컷에
    //       걸려 다시 이 Aspect가 실행되는 무한 재귀가 발생합니다.
    //       리포지토리는 service 패키지가 아니라서 가로채지지 않으므로 안전합니다.
    private final AuditLogRepository auditLogRepository;

    // @Around : 대상 메서드의 "실행 전후"를 모두 감쌀 수 있는 어드바이스(Advice).
    //   포인트컷 식 execution(* com.dongyang.assetmanager.service..*(..)) 의 의미:
    //     - 첫 * : 모든 반환 타입
    //     - service..* : service 패키지(및 하위)의 모든 클래스의 모든 메서드
    //     - (..) : 파라미터 개수/타입 무관
    //   즉 "service 패키지의 모든 메서드 실행"을 가로챕니다.
    @Around("execution(* com.dongyang.assetmanager.service..*(..))")
    public Object logAndAudit(ProceedingJoinPoint joinPoint) throws Throwable {

        long startTime = System.currentTimeMillis();

        // 실행되는 메서드 이름 (예: AssetService.create)
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = className + "." + joinPoint.getSignature().getName();

        try {
            // joinPoint.proceed() : 가로챈 "원래 메서드"를 실제로 실행시키는 호출.
            //                       이 줄이 없으면 원래 기능이 동작하지 않습니다.
            Object result = joinPoint.proceed();

            long elapsed = System.currentTimeMillis() - startTime;
            System.out.println("[AOP] " + methodName + " 성공 - 소요시간 " + elapsed + "ms");

            // 쓰기 작업이면 감사 로그를 남깁니다 (성공)
            recordIfWriteOperation(joinPoint, methodName, true);
            return result;

        } catch (Throwable t) {
            System.out.println("[AOP] " + methodName + " 실패 - 원인: " + t.getMessage());

            // 쓰기 작업이면 감사 로그를 남깁니다 (실패)
            recordIfWriteOperation(joinPoint, methodName, false);

            // 가로챘던 예외는 그대로 다시 던져서 원래의 예외 흐름을 유지합니다.
            throw t;
        }
    }

    // 메서드 이름이 쓰기 작업(등록/수정/삭제/할당/반납/권한변경)이면 감사 로그를 저장.
    private void recordIfWriteOperation(ProceedingJoinPoint joinPoint, String methodName, boolean success) {
        String name = joinPoint.getSignature().getName();

        boolean isWrite = name.startsWith("create")
                || name.startsWith("update")
                || name.startsWith("delete")
                || name.startsWith("assign")
                || name.startsWith("returnAsset")
                || name.startsWith("changeRole")
                || name.startsWith("join");

        if (!isWrite) {
            return; // 조회(read) 작업은 로그를 남기지 않음
        }

        // 인자 요약 (전달된 파라미터를 문자열로 변환, 너무 길면 자름)
        String detail = Arrays.toString(joinPoint.getArgs());
        if (detail.length() > 480) {
            detail = detail.substring(0, 480) + "...";
        }

        AuditLog log = AuditLog.builder()
                .actor(currentActor())
                .action(methodName)
                .detail(detail)
                .success(success)
                .createdAt(LocalDateTime.now())
                .build();

        auditLogRepository.save(log);
    }

    // 현재 로그인한 사용자(loginId)를 시큐리티 컨텍스트에서 꺼냅니다. 없으면 "anonymous".
    private String currentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "anonymous";
        }
        return auth.getName();
    }
}

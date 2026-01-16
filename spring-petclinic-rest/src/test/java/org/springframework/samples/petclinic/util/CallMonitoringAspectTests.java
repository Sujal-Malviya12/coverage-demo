package org.springframework.samples.petclinic.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;

class CallMonitoringAspectTest {

    @Test
    void shouldEnableAndDisableAspect() {
        CallMonitoringAspect aspect = new CallMonitoringAspect();

        aspect.setEnabled(false);
        assertThat(aspect.isEnabled()).isFalse();

        aspect.setEnabled(true);
        assertThat(aspect.isEnabled()).isTrue();
    }

    @Test
    void shouldResetCounters() {
        CallMonitoringAspect aspect = new CallMonitoringAspect();
        aspect.reset();

        assertThat(aspect.getCallCount()).isZero();
        assertThat(aspect.getCallTime()).isZero();
    }

    @Test
    void shouldTrackInvocationWhenEnabled() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        when(joinPoint.toShortString()).thenReturn("test");
        when(joinPoint.proceed()).thenAnswer(invocation -> {
            Thread.sleep(10);
            return "result";
        });

        CallMonitoringAspect aspect = new CallMonitoringAspect();

        Object result = aspect.invoke(joinPoint);

        assertThat(result).isEqualTo("result");
        assertThat(aspect.getCallCount()).isOne();
        assertThat(aspect.getCallTime()).isGreaterThan(0L);
    }

    @Test
    void shouldNotTrackWhenDisabled() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        when(joinPoint.proceed()).thenReturn("ok");

        CallMonitoringAspect aspect = new CallMonitoringAspect();
        aspect.setEnabled(false);

        Object result = aspect.invoke(joinPoint);

        assertThat(result).isEqualTo("ok");
        assertThat(aspect.getCallCount()).isZero();
        assertThat(aspect.getCallTime()).isZero();
        verify(joinPoint).proceed();
    }

    @Test
    void shouldIncrementOnException() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        when(joinPoint.proceed()).thenThrow(new RuntimeException("boom"));

        CallMonitoringAspect aspect = new CallMonitoringAspect();

        assertThatThrownBy(() -> aspect.invoke(joinPoint)).isInstanceOf(RuntimeException.class);
        assertThat(aspect.getCallCount()).isOne();
    }
}


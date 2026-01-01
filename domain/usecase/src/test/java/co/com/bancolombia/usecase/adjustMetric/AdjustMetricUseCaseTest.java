package co.com.bancolombia.usecase.adjustMetric;

import co.com.bancolombia.model.report.ReportEntity;
import co.com.bancolombia.model.report.dto.request.ApprovedMetrics;
import co.com.bancolombia.model.report.gateways.ReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AdjustMetricUseCaseTest {

    @Mock
    private ReportRepository reportRepository;

    private AdjustMetricUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AdjustMetricUseCase(reportRepository);
    }

    private ApprovedMetrics buildApprovedMetrics(Map<String, Object> valuesByName) {
        try {
            RecordComponent[] components = ApprovedMetrics.class.getRecordComponents();
            Class<?>[] paramTypes = new Class<?>[components.length];
            Object[] args = new Object[components.length];

            for (int i = 0; i < components.length; i++) {
                var comp = components[i];
                String name = comp.getName();
                Class<?> targetType = comp.getType();
                Object raw = valuesByName.get(name);

                paramTypes[i] = targetType;
                args[i] = coerceToType(raw, targetType);
            }

            @SuppressWarnings("unchecked")
            Constructor<ApprovedMetrics> ctor =
                    (Constructor<ApprovedMetrics>) ApprovedMetrics.class.getDeclaredConstructor(paramTypes);
            ctor.setAccessible(true);
            return ctor.newInstance(args);
        } catch (Exception e) {
            throw new RuntimeException("No se pudo construir ApprovedMetrics por reflexión", e);
        }
    }

    private Object coerceToType(Object raw, Class<?> target) {
        if (raw == null) return defaultForPrimitive(target);

        if (target.isInstance(raw)) return raw;

        if (target == String.class) return String.valueOf(raw);

        if (target == java.math.BigDecimal.class) {
            if (raw instanceof Number n) return new java.math.BigDecimal(n.toString());
            return new java.math.BigDecimal(raw.toString().trim());
        }

        if (target == Long.class || target == long.class) {
            if (raw instanceof Number n) return n.longValue();
            return Long.valueOf(raw.toString().trim());
        }
        if (target == Integer.class || target == int.class) {
            if (raw instanceof Number n) return n.intValue();
            return Integer.valueOf(raw.toString().trim());
        }
        if (target == Double.class || target == double.class) {
            if (raw instanceof Number n) return n.doubleValue();
            return Double.valueOf(raw.toString().trim());
        }
        if (target == Float.class || target == float.class) {
            if (raw instanceof Number n) return n.floatValue();
            return Float.valueOf(raw.toString().trim());
        }
        if (target == Short.class || target == short.class) {
            if (raw instanceof Number n) return n.shortValue();
            return Short.valueOf(raw.toString().trim());
        }
        if (target == Byte.class || target == byte.class) {
            if (raw instanceof Number n) return n.byteValue();
            return Byte.valueOf(raw.toString().trim());
        }
        if (target == Boolean.class || target == boolean.class) {
            if (raw instanceof Boolean b) return b;
            return Boolean.valueOf(raw.toString().trim());
        }

        if (target.isEnum()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object enumVal = Enum.valueOf((Class<Enum>) target, raw.toString().trim());
            return enumVal;
        }

        // Último recurso
        return target.cast(raw);
    }

    private Object defaultForPrimitive(Class<?> target) {
        if (target == boolean.class) return false;
        if (target == char.class) return '\0';
        if (target == byte.class) return (byte) 0;
        if (target == short.class) return (short) 0;
        if (target == int.class) return 0;
        if (target == long.class) return 0L;
        if (target == float.class) return 0f;
        if (target == double.class) return 0d;
        return null;
    }
    // ====================== Fin helper corregido ======================

    private ReportEntity entity(String metric, String value) {
        return ReportEntity.builder().metric(metric).value(value).build();
    }

    // ========== TESTS ==========

    @Test
    void sumaSobreMetricasExistentes_yInsertaCuandoNoExiste() {
        Map<String, Object> vals = new HashMap<>();
        vals.put("totalApprovedLoans", "3");            // si el record espera Long/long, se coacciona
        vals.put("totalApprovedLoanAmount", "100.50");  // si espera BigDecimal, se coacciona
        ApprovedMetrics metrics = buildApprovedMetrics(vals);

        when(reportRepository.findByMetric("totalApprovedLoans"))
                .thenReturn(Mono.just(entity("totalApprovedLoans", "5")));
        when(reportRepository.findByMetric("totalApprovedLoanAmount"))
                .thenReturn(Mono.empty());

        when(reportRepository.upsertMetric(any()))
                .thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(useCase.adjustMetric(metrics))
                .verifyComplete();

        ArgumentCaptor<ReportEntity> captor = ArgumentCaptor.forClass(ReportEntity.class);
        verify(reportRepository, times(2)).upsertMetric(captor.capture());

        var upserts = captor.getAllValues();
        ReportEntity loansUpsert = upserts.stream()
                .filter(e -> "totalApprovedLoans".equals(e.getMetric()))
                .findFirst().orElseThrow();
        ReportEntity amountUpsert = upserts.stream()
                .filter(e -> "totalApprovedLoanAmount".equals(e.getMetric()))
                .findFirst().orElseThrow();

        assertEquals("8", loansUpsert.getValue()); // 5 + 3
        assertEquals("100.5", new BigDecimal(amountUpsert.getValue()).stripTrailingZeros().toPlainString());
    }

    @Test
    void ignoraCamposNull() {
        Map<String, Object> vals = new HashMap<>();
        vals.put("totalApprovedLoans", "2");
        ApprovedMetrics metrics = buildApprovedMetrics(vals);

        when(reportRepository.findByMetric("totalApprovedLoans"))
                .thenReturn(Mono.just(entity("totalApprovedLoans", "10")));
        when(reportRepository.upsertMetric(any()))
                .thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(useCase.adjustMetric(metrics))
                .verifyComplete();

        ArgumentCaptor<ReportEntity> captor = ArgumentCaptor.forClass(ReportEntity.class);
        verify(reportRepository, times(1)).upsertMetric(captor.capture());
        assertEquals("12", captor.getValue().getValue()); // 10 + 2
    }

    @Test
    void ignoraValoresCero() {
        Map<String, Object> vals = new HashMap<>();
        vals.put("totalApprovedLoans", "0");
        ApprovedMetrics metrics = buildApprovedMetrics(vals);

        StepVerifier.create(useCase.adjustMetric(metrics))
                .verifyComplete();

        verifyNoInteractions(reportRepository);
    }


    @Test
    void insertaCuandoNoExiste_partiendoDeCero() {
        Map<String, Object> vals = new HashMap<>();
        vals.put("totalApprovedLoanAmount", "250.00");
        ApprovedMetrics metrics = buildApprovedMetrics(vals);

        when(reportRepository.findByMetric("totalApprovedLoanAmount"))
                .thenReturn(Mono.empty());
        when(reportRepository.upsertMetric(any()))
                .thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(useCase.adjustMetric(metrics))
                .verifyComplete();

        ArgumentCaptor<ReportEntity> captor = ArgumentCaptor.forClass(ReportEntity.class);
        verify(reportRepository).upsertMetric(captor.capture());
        assertEquals("250.00", new BigDecimal(captor.getValue().getValue()).toPlainString());
    }

    @Test
    void propagaErrorSiUpsertFalla() {
        Map<String, Object> vals = new HashMap<>();
        vals.put("totalApprovedLoans", "1");
        ApprovedMetrics metrics = buildApprovedMetrics(vals);

        when(reportRepository.findByMetric("totalApprovedLoans"))
                .thenReturn(Mono.just(entity("totalApprovedLoans", "2")));
        when(reportRepository.upsertMetric(any()))
                .thenReturn(Mono.error(new RuntimeException("DB write error")));

        StepVerifier.create(useCase.adjustMetric(metrics))
                .expectErrorMatches(ex -> ex instanceof RuntimeException &&
                        "DB write error".equals(ex.getMessage()))
                .verify();
    }
}
package com.insanebiz.platform.util;

import com.insanebiz.platform.entity.TenantSequence;
import com.insanebiz.platform.repository.TenantSequenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EmployeeIdGenerator.
 * Tests sequential ID generation, concurrent generation, and duplicate prevention.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeIdGeneratorTest {

    @Mock
    private TenantSequenceRepository tenantSequenceRepository;

    @InjectMocks
    private EmployeeIdGenerator employeeIdGenerator;

    private static final Integer TEST_TENANT_ID = 1;
    private static final String TEST_TENANT_CODE = "NYKAA";

    @BeforeEach
    void setUp() {
        // Reset mocks before each test
        reset(tenantSequenceRepository);
    }

    @Test
    void testSequentialIdGeneration_SameTenant() {
        // Test that sequential IDs are generated correctly for the same tenant
        
        // Mock sequence increments
        when(tenantSequenceRepository.incrementEmployeeSequence(TEST_TENANT_ID))
                .thenReturn(1);

        // Mock sequence retrieval for first call
        TenantSequence sequence1 = new TenantSequence();
        sequence1.setTenantId(TEST_TENANT_ID);
        sequence1.setLastEmployeeSeq(1);
        
        when(tenantSequenceRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.of(sequence1));

        String employeeId1 = employeeIdGenerator.generateEmployeeId(TEST_TENANT_ID, TEST_TENANT_CODE);
        assertEquals("EMP-NYKAA-00001", employeeId1);

        // Mock sequence retrieval for second call
        TenantSequence sequence2 = new TenantSequence();
        sequence2.setTenantId(TEST_TENANT_ID);
        sequence2.setLastEmployeeSeq(2);
        
        when(tenantSequenceRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.of(sequence2));

        String employeeId2 = employeeIdGenerator.generateEmployeeId(TEST_TENANT_ID, TEST_TENANT_CODE);
        assertEquals("EMP-NYKAA-00002", employeeId2);

        // Mock sequence retrieval for third call
        TenantSequence sequence3 = new TenantSequence();
        sequence3.setTenantId(TEST_TENANT_ID);
        sequence3.setLastEmployeeSeq(3);
        
        when(tenantSequenceRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.of(sequence3));

        String employeeId3 = employeeIdGenerator.generateEmployeeId(TEST_TENANT_ID, TEST_TENANT_CODE);
        assertEquals("EMP-NYKAA-00003", employeeId3);

        // Verify increment was called 3 times
        verify(tenantSequenceRepository, times(3)).incrementEmployeeSequence(TEST_TENANT_ID);
    }

    @Test
    void testConcurrentIdGeneration_NoDuplicates() throws InterruptedException, ExecutionException {
        // Test that concurrent ID generation doesn't produce duplicates
        
        int threadCount = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        Set<String> generatedIds = Collections.synchronizedSet(new HashSet<>());
        List<Future<String>> futures = new ArrayList<>();

        // Mock increment to always succeed
        when(tenantSequenceRepository.incrementEmployeeSequence(TEST_TENANT_ID))
                .thenReturn(1);

        // Mock sequence retrieval to return unique sequential values
        // Using a counter to simulate database sequence behavior
        final int[] counter = {0};
        when(tenantSequenceRepository.findById(TEST_TENANT_ID))
                .thenAnswer(invocation -> {
                    TenantSequence sequence = new TenantSequence();
                    sequence.setTenantId(TEST_TENANT_ID);
                    synchronized (counter) {
                        counter[0]++;
                        sequence.setLastEmployeeSeq(counter[0]);
                    }
                    return Optional.of(sequence);
                });

        // Submit concurrent tasks
        for (int i = 0; i < threadCount; i++) {
            Future<String> future = executorService.submit(() -> 
                employeeIdGenerator.generateEmployeeId(TEST_TENANT_ID, TEST_TENANT_CODE)
            );
            futures.add(future);
        }

        // Collect results
        for (Future<String> future : futures) {
            String employeeId = future.get();
            assertNotNull(employeeId);
            assertTrue(employeeId.startsWith("EMP-NYKAA-"));
            generatedIds.add(employeeId);
        }

        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);

        // Verify no duplicates
        assertEquals(threadCount, generatedIds.size(), 
                "All generated IDs should be unique");

        // Verify increment was called for each thread
        verify(tenantSequenceRepository, times(threadCount))
                .incrementEmployeeSequence(TEST_TENANT_ID);
    }

    @Test
    void testGenerateEmployeeId_FormatsCorrectly() {
        // Test that employee ID is formatted correctly with zero-padding
        
        when(tenantSequenceRepository.incrementEmployeeSequence(TEST_TENANT_ID))
                .thenReturn(1);

        // Test with sequence 1
        TenantSequence sequence1 = new TenantSequence();
        sequence1.setTenantId(TEST_TENANT_ID);
        sequence1.setLastEmployeeSeq(1);
        when(tenantSequenceRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.of(sequence1));

        String employeeId1 = employeeIdGenerator.generateEmployeeId(TEST_TENANT_ID, TEST_TENANT_CODE);
        assertEquals("EMP-NYKAA-00001", employeeId1);

        // Test with sequence 99
        TenantSequence sequence99 = new TenantSequence();
        sequence99.setTenantId(TEST_TENANT_ID);
        sequence99.setLastEmployeeSeq(99);
        when(tenantSequenceRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.of(sequence99));

        String employeeId99 = employeeIdGenerator.generateEmployeeId(TEST_TENANT_ID, TEST_TENANT_CODE);
        assertEquals("EMP-NYKAA-00099", employeeId99);

        // Test with sequence 12345
        TenantSequence sequence12345 = new TenantSequence();
        sequence12345.setTenantId(TEST_TENANT_ID);
        sequence12345.setLastEmployeeSeq(12345);
        when(tenantSequenceRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.of(sequence12345));

        String employeeId12345 = employeeIdGenerator.generateEmployeeId(TEST_TENANT_ID, TEST_TENANT_CODE);
        assertEquals("EMP-NYKAA-12345", employeeId12345);
    }

    @Test
    void testGenerateEmployeeId_ThrowsException_WhenSequenceNotFound() {
        // Test that exception is thrown when tenant sequence doesn't exist
        
        when(tenantSequenceRepository.incrementEmployeeSequence(TEST_TENANT_ID))
                .thenReturn(0); // No rows updated

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> employeeIdGenerator.generateEmployeeId(TEST_TENANT_ID, TEST_TENANT_CODE)
        );

        assertTrue(exception.getMessage().contains("Tenant sequence not found"));
        assertTrue(exception.getMessage().contains(TEST_TENANT_ID.toString()));
    }

    @Test
    void testGenerateEmployeeId_ThrowsException_WhenSequenceNotFoundAfterIncrement() {
        // Test that exception is thrown when sequence can't be retrieved after increment
        
        when(tenantSequenceRepository.incrementEmployeeSequence(TEST_TENANT_ID))
                .thenReturn(1);
        
        when(tenantSequenceRepository.findById(TEST_TENANT_ID))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> employeeIdGenerator.generateEmployeeId(TEST_TENANT_ID, TEST_TENANT_CODE)
        );

        assertTrue(exception.getMessage().contains("Tenant sequence not found"));
    }

    @Test
    void testGenerateEmployeeId_DifferentTenants() {
        // Test that different tenants get different ID sequences
        
        Integer tenant1Id = 1;
        String tenant1Code = "NYKAA";
        Integer tenant2Id = 2;
        String tenant2Code = "FLIPKART";

        // Mock for tenant 1
        when(tenantSequenceRepository.incrementEmployeeSequence(tenant1Id))
                .thenReturn(1);
        TenantSequence sequence1 = new TenantSequence();
        sequence1.setTenantId(tenant1Id);
        sequence1.setLastEmployeeSeq(5);
        when(tenantSequenceRepository.findById(tenant1Id))
                .thenReturn(Optional.of(sequence1));

        // Mock for tenant 2
        when(tenantSequenceRepository.incrementEmployeeSequence(tenant2Id))
                .thenReturn(1);
        TenantSequence sequence2 = new TenantSequence();
        sequence2.setTenantId(tenant2Id);
        sequence2.setLastEmployeeSeq(3);
        when(tenantSequenceRepository.findById(tenant2Id))
                .thenReturn(Optional.of(sequence2));

        String employeeId1 = employeeIdGenerator.generateEmployeeId(tenant1Id, tenant1Code);
        String employeeId2 = employeeIdGenerator.generateEmployeeId(tenant2Id, tenant2Code);

        assertEquals("EMP-NYKAA-00005", employeeId1);
        assertEquals("EMP-FLIPKART-00003", employeeId2);
        assertNotEquals(employeeId1, employeeId2);
    }
}

package com.insanebiz.platform.service;

import com.insanebiz.platform.config.CacheConfig;
import com.insanebiz.platform.dto.response.EffectivePermissionsResponse;
import com.insanebiz.platform.entity.DesignationModulePermission;
import com.insanebiz.platform.entity.Employee;
import com.insanebiz.platform.entity.User;
import com.insanebiz.platform.entity.UserModulePermission;
import com.insanebiz.platform.exception.EmployeeNotFoundException;
import com.insanebiz.platform.repository.DesignationModulePermissionRepository;
import com.insanebiz.platform.repository.EmployeeRepository;
import com.insanebiz.platform.repository.UserModulePermissionRepository;
import com.insanebiz.platform.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation of PermissionService for permission resolution.
 * Merges designation-level permissions with user-level overrides.
 */
@Service
public class PermissionServiceImpl implements PermissionService {

    private static final Logger logger = LoggerFactory.getLogger(PermissionServiceImpl.class);

    private final EmployeeRepository employeeRepository;
    private final DesignationModulePermissionRepository designationModulePermissionRepository;
    private final UserModulePermissionRepository userModulePermissionRepository;
    private final UserRepository userRepository;

    public PermissionServiceImpl(
            EmployeeRepository employeeRepository,
            DesignationModulePermissionRepository designationModulePermissionRepository,
            UserModulePermissionRepository userModulePermissionRepository,
            UserRepository userRepository) {
        this.employeeRepository = employeeRepository;
        this.designationModulePermissionRepository = designationModulePermissionRepository;
        this.userModulePermissionRepository = userModulePermissionRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Cacheable(value = CacheConfig.PERMISSIONS_CACHE, key = "'permissions:' + #tenantId + ':' + #employeeId")
    @Transactional(readOnly = true)
    public EffectivePermissionsResponse resolvePermissions(Integer tenantId, Long employeeId) {
        logger.debug("Resolving permissions for employee {} in tenant {} (cache miss)", employeeId, tenantId);

        // Fetch employee with tenant isolation
        Employee employee = employeeRepository.findByIdAndTenantId(employeeId, tenantId)
                .orElseThrow(() -> new EmployeeNotFoundException(tenantId, employeeId));

        // Get designation ID
        Integer designationId = employee.getDesignation().getId();

        // Retrieve designation module permissions
        List<DesignationModulePermission> designationPermissions =
                designationModulePermissionRepository.findByTenantIdAndDesignationId(tenantId, designationId);

        logger.debug("Found {} designation permissions for designation {}", 
                designationPermissions.size(), designationId);

        // Build base permissions map from designation
        Map<String, EffectivePermissionsResponse.ModulePermissions> permissionsMap = new HashMap<>();
        for (DesignationModulePermission dp : designationPermissions) {
            EffectivePermissionsResponse.ModulePermissions modulePerms = 
                    new EffectivePermissionsResponse.ModulePermissions(
                            dp.getCanView(),
                            dp.getCanCreate(),
                            dp.getCanEdit(),
                            dp.getCanApply(),
                            dp.getCanPrint(),
                            dp.getCanApprove()
                    );
            permissionsMap.put(dp.getModuleName(), modulePerms);
        }

        // Retrieve user for user-level overrides
        User user = userRepository.findByTenantIdAndEmployeeId(tenantId, employeeId)
                .orElse(null);

        if (user != null) {
            // Retrieve user module permission overrides
            List<UserModulePermission> userPermissions =
                    userModulePermissionRepository.findByTenantIdAndUserId(tenantId, user.getId());

            logger.debug("Found {} user permission overrides for user {}", 
                    userPermissions.size(), user.getId());

            // Merge user overrides - user overrides take precedence
            for (UserModulePermission up : userPermissions) {
                EffectivePermissionsResponse.ModulePermissions modulePerms = 
                        new EffectivePermissionsResponse.ModulePermissions(
                                up.getCanView(),
                                up.getCanCreate(),
                                up.getCanEdit(),
                                up.getCanApply(),
                                up.getCanPrint(),
                                up.getCanApprove()
                        );
                // Override or add new module permission
                permissionsMap.put(up.getModuleName(), modulePerms);
            }
        }

        // Build response
        EffectivePermissionsResponse response = new EffectivePermissionsResponse();
        response.setEmployeeId(employeeId);
        response.setTenantId(tenantId);
        response.setPermissions(permissionsMap);

        logger.debug("Resolved {} module permissions for employee {}", permissionsMap.size(), employeeId);

        return response;
    }

    @Override
    public void invalidatePermissionCache(Integer tenantId, Integer designationId) {
        logger.debug("Invalidating permission cache for designation {} in tenant {}", designationId, tenantId);

        // Find all employees with this designation
        List<Employee> employees = employeeRepository.findByTenantIdAndDesignation_Id(tenantId, designationId);

        logger.debug("Found {} employees with designation {} to invalidate cache", 
                employees.size(), designationId);

        // Evict cache for each employee
        for (Employee employee : employees) {
            evictPermissionCache(tenantId, employee.getId());
        }

        logger.info("Invalidated permission cache for {} employees in designation {}", 
                employees.size(), designationId);
    }

    /**
     * Evict cache entry for a specific employee.
     * This is a helper method to support cache eviction.
     */
    @CacheEvict(value = CacheConfig.PERMISSIONS_CACHE, key = "'permissions:' + #tenantId + ':' + #employeeId")
    public void evictPermissionCache(Integer tenantId, Long employeeId) {
        logger.debug("Evicting cache for employee {} in tenant {}", employeeId, tenantId);
    }
}

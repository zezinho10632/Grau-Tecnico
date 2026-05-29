package com.grau.tecnico.audit.repository

import com.grau.tecnico.audit.entity.AdminAuditLogEntity
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository

interface AdminAuditLogRepository : JpaRepository<AdminAuditLogEntity, UUID>

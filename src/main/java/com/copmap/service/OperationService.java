package com.copmap.service;

import com.copmap.dto.OperationDTO;
import com.copmap.entity.ActionType;
import com.copmap.entity.Operation;
import com.copmap.entity.Status;
import com.copmap.entity.User;
import com.copmap.repository.AuditRepository;
import com.copmap.repository.LocationRepository;
import com.copmap.repository.OperationRepository;
import com.copmap.repository.AlertRepository;
import com.copmap.repository.AssignmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.UUID;

import com.copmap.entity.Assignment;
import com.copmap.entity.Alert;
import com.copmap.entity.Location;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

@Service
public class OperationService {

    @Autowired
    private OperationRepository repository;

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private AuditRepository auditRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public Operation create(OperationDTO dto) {
        Operation op = new Operation();
        op.setType(dto.getType());
        op.setArea(dto.getArea());
        op.setStartTime(dto.getStartTime());
        op.setEndTime(dto.getEndTime());
        User creator = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        op.setCreator(creator);
        Operation saved = repository.save(op);
        redisTemplate.opsForValue().set("operation:" + saved.getId(), saved);
        auditService.logAction(ActionType.CREATE, creator.getId(), saved.getId(),
                "Operation created of type " + saved.getType());
        return saved;
    }

    public void assign(UUID opId, UUID userId) {
        assignmentService.assignToOperation(opId, userId);
        User actor = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        auditService.logAction(ActionType.ASSIGN, actor.getId(), opId,
                "Assigned user " + userId + " to operation");
    }

    public void close(UUID id) {
        Operation op = repository.findById(id).orElseThrow();
        op.setStatus(Status.CLOSED);
        repository.save(op);
        redisTemplate.delete("operation:" + id);
        User actor = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        auditService.logAction(ActionType.CLOSE, actor.getId(), id, "Operation closed");
    }

    public byte[] generateReport(UUID id) {
        Operation op = repository.findById(id).orElseThrow();

        List<Assignment> assignments = assignmentRepository.findByOperationId(id);
        List<Alert> alerts = alertRepository.findByOperationId(id);
        List<Location> locations = locationRepository.findTop50ByOperationIdOrderByTimestampDesc(id);
        var audits = auditRepository.findByOperationIdOrderByTimestampAsc(id);

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();

            document.add(new Paragraph("CopMap Operation Report"));
            document.add(new Paragraph("Operation ID: " + op.getId()));
            document.add(new Paragraph("Type: " + op.getType()));
            document.add(new Paragraph("Area (GeoJSON): " + op.getArea()));
            document.add(new Paragraph("Start: " + op.getStartTime()));
            document.add(new Paragraph("End: " + op.getEndTime()));
            document.add(new Paragraph("Status: " + op.getStatus()));
            document.add(new Paragraph("Creator: " + (op.getCreator() != null ? op.getCreator().getUsername() : "N/A")));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Assignments:"));
            for (Assignment a : assignments) {
                document.add(new Paragraph(" - User: " + a.getUser().getUsername() + " at " + a.getAssignedTime()));
            }
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Recent Locations:"));
            for (Location l : locations) {
                document.add(new Paragraph(" - User: " + l.getUser().getUsername() +
                        " at (" + l.getLatitude() + ", " + l.getLongitude() + ") " +
                        " time=" + l.getTimestamp()));
            }
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Alerts:"));
            for (Alert alert : alerts) {
                document.add(new Paragraph(" - [" + alert.getTimestamp() + "] " +
                        alert.getType() + " by " + alert.getUser().getUsername() +
                        " - " + alert.getDescription()));
            }
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Audit Trail:"));
            audits.forEach(audit -> {
                try {
                    document.add(new Paragraph(" - [" + audit.getTimestamp() + "] " +
                            audit.getActionType() + " by userId=" + audit.getUserId() +
                            " details=" + audit.getDetails()));
                } catch (Exception e) {
                    // ignore single line failures to keep report generation robust
                }
            });

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate report PDF", e);
        }
    }
}

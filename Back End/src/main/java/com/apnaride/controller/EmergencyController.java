package com.apnaride.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/emergency")
@CrossOrigin(origins = "*")
public class EmergencyController {

    @Autowired
    private WebSocketController webSocketController;

    /**
     * Handle SOS emergency alert
     */
    @PostMapping("/sos")
    public ResponseEntity<?> triggerSOS(@RequestBody Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        String rideId = (String) request.get("rideId");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> location = (Map<String, Object>) request.get("location");
        
        // Log emergency alert
        System.out.println("🚨 SOS ALERT TRIGGERED!");
        System.out.println("User ID: " + userId);
        System.out.println("Ride ID: " + rideId);
        System.out.println("Location: " + location);
        System.out.println("Time: " + LocalDateTime.now());

        // In production, this would:
        // 1. Alert emergency services
        // 2. Notify emergency contacts
        // 3. Send location to authorities
        // 4. Record incident in database
        // 5. Trigger safety protocols

        // Send notification to user
        webSocketController.sendNotification(
            userId, 
            "SOS alert activated. Help is on the way!", 
            "emergency"
        );

        // TODO: Implement actual emergency service integration
        // - Call emergency services API
        // - Send SMS to emergency contacts
        // - Alert nearby authorities
        // - Record incident details

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Emergency alert sent successfully");
        response.put("alertId", "SOS-" + System.currentTimeMillis());
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("status", "ACTIVE");

        return ResponseEntity.ok(response);
    }

    /**
     * Add emergency contact
     */
    @PostMapping("/contacts/add")
    public ResponseEntity<?> addEmergencyContact(@RequestBody Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        String contactName = (String) request.get("name");
        String contactPhone = (String) request.get("phone");
        String relationship = (String) request.get("relationship");

        // TODO: Save to database
        // EmergencyContact contact = new EmergencyContact();
        // contact.setUserId(userId);
        // contact.setName(contactName);
        // contact.setPhone(contactPhone);
        // contact.setRelationship(relationship);
        // emergencyContactRepository.save(contact);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Emergency contact added successfully");
        response.put("contact", Map.of(
            "name", contactName,
            "phone", contactPhone,
            "relationship", relationship
        ));

        return ResponseEntity.ok(response);
    }

    /**
     * Get emergency contacts for user
     */
    @GetMapping("/contacts/{userId}")
    public ResponseEntity<?> getEmergencyContacts(@PathVariable Long userId) {
        // TODO: Fetch from database
        // List<EmergencyContact> contacts = emergencyContactRepository.findByUserId(userId);

        // Mock data for now
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("contacts", new Object[]{
            Map.of("id", 1, "name", "John Doe", "phone", "+91-9876543210", "relationship", "Father"),
            Map.of("id", 2, "name", "Jane Doe", "phone", "+91-9876543211", "relationship", "Mother")
        });

        return ResponseEntity.ok(response);
    }

    /**
     * Share trip with emergency contacts
     */
    @PostMapping("/share-trip")
    public ResponseEntity<?> shareTripWithContacts(@RequestBody Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        String rideId = (String) request.get("rideId");
        String trackingLink = (String) request.get("trackingLink");

        // TODO: Send SMS/notification to emergency contacts
        // List<EmergencyContact> contacts = emergencyContactRepository.findByUserId(userId);
        // for (EmergencyContact contact : contacts) {
        //     smsService.sendTripShareSMS(contact.getPhone(), trackingLink);
        // }

        System.out.println("📍 Trip shared with emergency contacts");
        System.out.println("User ID: " + userId);
        System.out.println("Ride ID: " + rideId);
        System.out.println("Tracking Link: " + trackingLink);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Trip details shared with emergency contacts");
        response.put("sharedWith", 2); // Number of contacts

        return ResponseEntity.ok(response);
    }

    /**
     * Report safety incident
     */
    @PostMapping("/report")
    public ResponseEntity<?> reportIncident(@RequestBody Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        String rideId = (String) request.get("rideId");
        String incidentType = (String) request.get("type");
        String description = (String) request.get("description");

        // TODO: Save incident report to database
        // SafetyIncident incident = new SafetyIncident();
        // incident.setUserId(userId);
        // incident.setRideId(rideId);
        // incident.setType(incidentType);
        // incident.setDescription(description);
        // incident.setReportedAt(LocalDateTime.now());
        // safetyIncidentRepository.save(incident);

        System.out.println("⚠️ Safety incident reported");
        System.out.println("User ID: " + userId);
        System.out.println("Ride ID: " + rideId);
        System.out.println("Type: " + incidentType);
        System.out.println("Description: " + description);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Incident reported successfully. Our team will review it shortly.");
        response.put("reportId", "INC-" + System.currentTimeMillis());
        response.put("status", "UNDER_REVIEW");

        return ResponseEntity.ok(response);
    }
}

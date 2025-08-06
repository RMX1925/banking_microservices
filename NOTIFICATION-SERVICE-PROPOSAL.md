# 📱 Notification Service - New Microservice Proposal

## Overview

A dedicated microservice to handle all notifications across the banking platform.

## Service Details

- **Port**: 8084
- **Service Name**: notification-service
- **Database**: H2 (for development)

## Core Features

### 1. Notification Types

- **Email Notifications**
- **SMS Notifications**
- **In-App Notifications**
- **Push Notifications** (mobile ready)

### 2. Notification Triggers

- Account Created
- Transaction Completed
- Low Balance Alert
- Large Transaction Alert
- Login from New Device
- Password Changed
- Account Status Changed

### 3. User Preferences

- Notification Preferences per User
- Channel Preferences (Email/SMS/App)
- Notification Frequency Settings
- Do Not Disturb Hours

### 4. Notification Templates

- HTML Email Templates
- SMS Message Templates
- Rich Push Notification Templates
- Multi-language Support

## Technical Implementation

### Dependencies

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

### Database Schema

```sql
-- Notifications table
CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    subject VARCHAR(255),
    content TEXT NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    sent_at TIMESTAMP,
    retry_count INT DEFAULT 0
);

-- User notification preferences
CREATE TABLE user_notification_preferences (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    email_enabled BOOLEAN DEFAULT true,
    sms_enabled BOOLEAN DEFAULT false,
    app_enabled BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### API Endpoints

```yaml
POST /api/notifications/send - Send notification
GET /api/notifications/user/{userId} - Get user notifications
PUT /api/notifications/{id}/read - Mark as read
GET /api/notifications/preferences/{userId} - Get user preferences
PUT /api/notifications/preferences/{userId} - Update preferences
GET /api/notifications/templates - Get available templates
```

### Integration Points

- **User Service**: User events (registration, login, profile changes)
- **Account Service**: Account events (creation, status changes, low balance)
- **Transaction Service**: Transaction events (completed, failed, large amounts)

## Implementation Steps

### Phase 1: Basic Email Notifications (1-2 weeks)

1. Create notification-service module
2. Implement email sending capability
3. Create basic notification entity and repository
4. Add endpoints for sending and retrieving notifications

### Phase 2: Event Integration (1 week)

1. Add notification calls to existing services
2. Implement async notification processing
3. Add notification preferences

### Phase 3: SMS & Templates (1 week)

1. Add SMS integration
2. Create HTML email templates
3. Add notification history and status tracking

## Benefits

- **Centralized** notification management
- **Scalable** notification processing
- **User control** over notification preferences
- **Audit trail** of all notifications sent
- **Easy integration** with existing services

## Sample Implementation

### Notification Entity

```java
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    private NotificationChannel channel;

    private String subject;
    private String content;

    @Enumerated(EnumType.STRING)
    private NotificationStatus status = NotificationStatus.PENDING;

    // ... timestamps and other fields
}
```

### Notification Controller

```java
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @PostMapping("/send")
    public ResponseEntity<NotificationResponseDto> sendNotification(
            @RequestBody NotificationRequestDto request) {
        // Send notification logic
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationResponseDto>> getUserNotifications(
            @PathVariable Long userId) {
        // Get user notifications
    }
}
```

## Integration Example

### In Transaction Service (after successful transaction):

```java
// After successful transaction
notificationClient.sendNotification(new NotificationRequestDto(
    userId,
    NotificationType.TRANSACTION_COMPLETED,
    NotificationChannel.EMAIL,
    "Transaction Completed",
    "Your transaction of $" + amount + " has been completed successfully."
));
```

This notification service would immediately add value to the banking platform while being simple enough to implement quickly.

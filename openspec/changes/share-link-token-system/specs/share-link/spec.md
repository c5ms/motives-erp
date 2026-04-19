## ADDED Requirements

### Requirement: Generate share link

The system SHALL allow internal users to generate a temporary share link for business objects.

#### Scenario: Generate link for material request
- **WHEN** internal user clicks "Generate Share Link" button on material request detail page
- **THEN** system creates a JWT token with configurable expiration time
- **AND** system stores ShareLink record in database with targetType="MATERIAL_REQUEST", targetId=materialRequestId
- **AND** system returns shareable URL in format `/share/{token}`

#### Scenario: Configure expiration time
- **WHEN** user generates link with custom expiration days
- **THEN** system validates expiration days against system parameter SHARE_LINK_MAX_EXPIRE_DAYS
- **AND** if exceeds maximum, system rejects with error message
- **AND** if within limit, system sets expireAt accordingly

#### Scenario: Default expiration time
- **WHEN** user generates link without specifying expiration
- **THEN** system uses system parameter SHARE_LINK_DEFAULT_EXPIRE_DAYS as default expiration

### Requirement: Access business object via share link

The system SHALL allow external users to access business objects via share link without authentication.

#### Scenario: Valid link access
- **WHEN** external user accesses `/share/{token}` with valid non-expired JWT token
- **THEN** system validates JWT signature and expiration
- **AND** system queries ShareLink record by token's jti field
- **AND** system grants temporary read permission for targetType and targetId
- **AND** system returns business object detail view
- **AND** system logs access in ShareLinkAccess table

#### Scenario: Expired link access
- **WHEN** external user accesses `/share/{token}` with expired JWT token
- **THEN** system rejects access with error message "Link expired"
- **AND** system does NOT log access attempt

#### Scenario: Invalid token access
- **WHEN** external user accesses `/share/{token}` with invalid or forged JWT token
- **THEN** system rejects access with error message "Invalid link"
- **AND** system does NOT log access attempt

#### Scenario: Manually disabled link
- **WHEN** external user accesses `/share/{token}` where ShareLink.active=false
- **THEN** system rejects access with error message "Link disabled"
- **AND** system logs access attempt for security audit

### Requirement: Manage share links

The system SHALL allow link creators to view and manage generated share links.

#### Scenario: View link list
- **WHEN** user navigates to share link management page
- **THEN** system displays list of links created by current user
- **AND** each link shows target object type, target object ID, creation time, expiration time, status (active/expired)

#### Scenario: Disable link
- **WHEN** user clicks "Disable" button on an active link
- **THEN** system sets ShareLink.active=false
- **AND** future access attempts are rejected
- **AND** system preserves historical record (no deletion)

#### Scenario: Regenerate link
- **WHEN** user clicks "Regenerate" button on expired link
- **THEN** system creates new ShareLink record with new JWT token
- **AND** old link remains in database with active=false
- **AND** system returns new shareable URL

### Requirement: Audit link access

The system SHALL record all access attempts for security audit.

#### Scenario: Successful access logged
- **WHEN** external user successfully accesses business object via valid link
- **THEN** system creates ShareLinkAccess record with:
  - shareLinkId
  - accessAt (current timestamp)
  - clientIp
  - userAgent

#### Scenario: Failed access logged selectively
- **WHEN** external user attempts access with disabled link
- **THEN** system logs access attempt with clientIp
- **WHEN** external user attempts access with invalid/expired token
- **THEN** system does NOT log attempt (avoid noise)

### Requirement: Extend to multiple business object types

The system SHALL support share links for multiple business object types with unified data model.

#### Scenario: Share different object types
- **WHEN** system generates links for MATERIAL_REQUEST, PURCHASE_CONTRACT, PRODUCTION_ORDER
- **THEN** all use same ShareLink entity with targetType field differentiation
- **AND** access endpoint `/share/{token}` routes to appropriate controller based on targetType
- **AND** targetId references corresponding business object ID

#### Scenario: Add new object type support
- **WHEN** developer adds new targetType constant (e.g., "DELIVERY_ORDER")
- **THEN** no schema change required (ShareLink entity already supports)
- **AND** only requires adding routing logic in share controller
- **AND** frontend adds "Generate Link" button to new object type's detail page
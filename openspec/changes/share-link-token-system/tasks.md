## 1. Domain Layer - Data Model

- [ ] 1.1 Create ShareLink entity (targetType, targetId, token, expireAt, createdAt, createdBy, active)
- [ ] 1.2 Create ShareLinkAccess entity (shareLinkId, accessAt, clientIp, userAgent)
- [ ] 1.3 Create ShareLinkRepository with query methods (findByToken, findByCreatedBy, findByTargetTypeAndTargetId)
- [ ] 1.4 Create ShareLinkAccessRepository

## 2. Framework Layer - JWT Infrastructure

- [ ] 2.1 Create ShareLinkJwtService (generateToken, validateToken, parseClaims)
- [ ] 2.2 Define JWT claims structure (targetType, targetId, exp, iat, jti)
- [ ] 2.3 Create ShareLinkUserDetails (temporary user for link access with specific permissions)

## 3. Application Layer - Business Logic

- [ ] 3.1 Create ShareLinkService (generateLink, disableLink, regenerateLink, getLinksByCreator)
- [ ] 3.2 Create ShareLinkController (/api/share-links endpoints: POST generate, GET list, PUT disable)
- [ ] 3.3 Create ShareAccessController (/share/{token} endpoint with routing logic)
- [ ] 3.4 Implement access logging (ShareLinkAccessService with async logging)

## 4. System Configuration

- [ ] 4.1 Add system parameters SHARE_LINK_DEFAULT_EXPIRE_DAYS, SHARE_LINK_MAX_EXPIRE_DAYS
- [ ] 4.2 Create SysParameter queries for expiration configuration

## 5. Integration - Material Request

- [ ] 5.1 Add "Generate Share Link" endpoint to MaterialRequestController
- [ ] 5.2 Create MaterialRequestShareService (wrap ShareLinkService for material request context)
- [ ] 5.3 Update MaterialRequestController to support share link access routing

## 6. Frontend - Link Management

- [ ] 6.1 Create ShareLinkApi (generateLink, listLinks, disableLink, regenerateLink)
- [ ] 6.2 Create ShareLinkDto, ShareLinkQuery TypeScript models
- [ ] 6.3 Add "Generate Share Link" button to MaterialRequestDetail.vue
- [ ] 6.4 Create ShareLinkMgr.vue (link management page with list, disable, regenerate actions)

## 7. Frontend - Public Access

- [ ] 7.1 Create ShareAccessPage.vue (public access page at /share/:token route)
- [ ] 7.2 Create MaterialRequestPublicView.vue (read-only view for external users)
- [ ] 7.3 Add route configuration for /share/:token
- [ ] 7.4 Handle error states (expired, invalid, disabled links)

## 8. Testing & Validation

- [ ] 8.1 Write unit tests for ShareLinkJwtService (token generation, validation, expiration)
- [ ] 8.2 Write unit tests for ShareLinkService (generate, disable, regenerate logic)
- [ ] 8.3 Manual test: generate link, access via link, verify expiration, disable link, regenerate
- [ ] 8.4 Verify access logging in ShareLinkAccess table
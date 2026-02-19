Airline Baggage Tracking — Pre-Interview Exam

This repository contains two versions:
- starter: skeleton code for candidates
- solution: reference implementation

Both are Maven projects. To build and run tests:

mvn -q -DskipTests=false test

The CharacterizationTest must remain unchanged in both projects.



### Package Structure
Organized into dto, enumeration, formatter,
integrations, repository, service packages
for clear separation of concerns.

### Formatters
ReportFormatter interface allows adding new
formats without changing BaggageService (Open/Closed Principle).

### Subscription Tiers
SubscriptionPackage enum defines fixed tier limits.
Subscription tracks usage. SubscriptionService
validates all business rules before delegating to BaggageService.

### Business Rules
- All tiers: transfers blocked
- Tier 1: cannot inquire lost bags
- Tier 2 & 3: can inquire lost bags
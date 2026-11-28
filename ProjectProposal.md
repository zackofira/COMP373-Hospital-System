Project Title: Hospital Room Availability Management System (Small Project)

Problem Statement: 
Hospitals have many rooms within them which serve and harbor patients. Because hospital service can be time-critical, it is important to know which rooms are actively occupied or out-of-service.
This type of system is important because it is part of the organizations that help save lives. It is interesting because these types of systems exist already, so building a smaller-scale model of one helps to build experience understanding real-world systems.

Project Description:
The system will allow a user to signify rooms in a hospital that are occupied or need maintenance, by assigning a patient to a room or submitting a maintenance request. Users will also be able to clear up rooms by submitting that either a patient has been discharged, or that maintenance has been completed.
Like in the sample, there will be 3 interfaces, one for Rooms, one for Room occupation, and one for Ongoing Maintenance. They will not call each other directly and instead publish and pull from an event bus.

Goals and Deliverables:
The ability to submit rooms for maintenance, signify rooms are occupied, clear/remove these markers, and the ability to look up rooms to see their status.
Looking up patients to find what room they are in is an interesting case that doesn’t quite fit the original scope, and a UI would be very useful considering the target demographic but is probably not feasible within the time limit.

Target Users:
The target user base is hospital staff, most likely nurse/doctor assistants, maintenance people, and the hospital helpdesk.
Proposed Architectural Style:
Event-driven architecture: Instead of calling each other directly, the different components will interact by publishing events to an event-bus, where other components will then read those events. The real-time use of event-driven architecture also meshes well with the need for fast access to information in our projected scenario.

Preliminary Object-Oriented or Other Design:
There will have to be classes for MaintenanceService, RoomService, and OccupationService. We will also have events such as MaintenanceRequest, MaintenanceFinish, PatientRequest, PatientDischarge, etc. Interactions will be handled by an Event Bus.

Feasibility and Tools:
We haven’t built according to Event-driven architecture, but the scope has been kept to a level we feel is easy considering our background and familiarity with OOP.
We will most likely be building with Java and testing with JUnit like in the previous assignment

Future Exploration:
Obviously event-driven architecture, but also use of interfaces to define our class behavior.

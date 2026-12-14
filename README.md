# Mobile App Proposal - TrackTrack
## Update
* I was not able to add ticket price functionality. In the time required I couldn't collect and set up the required data. The spec is unedited so you could see the plan. Perhaps in the future I could return to this project and finish it.
* Android Studio consistently found "Warnings" at each commit I made but never gave any insight as to what those warnings were about. The "breakdown/review" option was simply not functional. I apologize if there is any reason you cannot run the application.

## Overview

TrackTrack is a working name. 

There used to be a very convenient website called GetThere.ie. What it did was take the timetable for each journey an IrishRail train (and BusEireann bus) went on and show it in a timeline view for the user to easily see. It has been down for a very long time.
IrishRail has the journey planner on their own website but it's less convenient to use. They also have a mobile app where buttons redirect to the website instead of working in the app itself. TrackTrack is an attempt to make up for the shortcomings of both apps. It will have the convenience of the GetThere.ie but introduce a few features from IrishRail.ie and wrap them in an aesthetically pleasing UI.

Users will be able to look at train times, save routes for repeated viewing, see a map display of the train journey and check the prices of boarding.

## Database

``TrackTrack`` stores its data in a local Room database, so it works offline. The timetable data comes from Irish Rail's GTFS (General Transit Feed Specification) schedule, which TFI publishes as open data. The GTFS text files are bundled in the app's assets folder and imported into the database the first time the app launches.

The database has two groups of tables: timetable tables from GTFS, and tables created by the app. The GTFS tables contain extra attributes that are not listed here because the app does not use them.

### How journeys are found

The app finds journeys by searching for trips that stop at the chosen origin and then at the chosen destination, where the origin has a lower stop sequence than the destination. The Calendar tables decide which days each trip runs. This also gives every stop and time between the origin and destination for each trip.

### GTFS tables

**Stop**

| Attribute | Datatype |
| --- | --- |
| StopId | String |
| StopName | String |
| Latitude | Double |
| Longitude | Double |

**Route**

| Attribute | Datatype |
| --- | --- |
| RouteId | String |
| ShortName | String |
| LongName | String |

**Trip**

| Attribute | Datatype |
| --- | --- |
| TripId | String |
| RouteId | String |
| ServiceId | String |
| Headsign | String |

**Stop Time**

| Attribute | Datatype |
| --- | --- |
| TripId | String |
| StopSequence | Int |
| StopId | String |
| ArrivalTime | Int (seconds after midnight) |
| DepartureTime | Int (seconds after midnight) |

Times are stored as seconds after midnight, because GTFS uses values past 24:00:00 for trains that run after midnight.

**Calendar** (the weekly pattern for each service)

| Attribute | Datatype |
| --- | --- |
| ServiceId | String |
| Monday to Sunday | Int (1 = runs, 0 = does not run), one column per day |
| StartDate | String (yyyyMMdd) |
| EndDate | String (yyyyMMdd) |

**Calendar Dates** (exceptions to the weekly pattern, such as bank holidays)

| Attribute | Datatype |
| --- | --- |
| ServiceId | String |
| Date | String (yyyyMMdd) |
| ExceptionType | Int (1 = service added, 2 = service removed) |

### App tables: fares

GTFS does not include fares, so these two tables are filled in manually from Irish Rail's published fares, for the lines the app covers.

**Ticket Type**

| Attribute    | Datatype          | Options                                                  |
| ------------ | ----------------- | -------------------------------------------------------- |
| TicketTypeId | Int               |                                                          |
| Passenger    | String            | Adult, Child, Student / Young Adult                      |
| Product      | String            | Single, Return, Day Return, Open Return, Weekly, Monthly |
| Tier         | String (optional) | Low Fare, Medium Flex, Full Fare / Flexible, First Class |

Tier only applies to some products, so it is empty where it does not apply.

**Fare**

| Attribute         | Datatype |
| ----------------- | -------- |
| OriginStopId      | String   |
| DestinationStopId | String   |
| TicketTypeId      | Int      |
| Price             | Float    |

### App tables: user choice

These tables store only what the user does in the app: the journeys they save, their recent searches and their preferences. The timetable data is not entered by users.

**Saved**

| Attribute | Datatype |
| --- | --- |
| SavedId | Int |
| OriginStopId | String |
| DestinationStopId | String |

**Recent**

| Attribute | Datatype |
| --- | --- |
| RecentId | Int |
| OriginStopId | String |
| DestinationStopId | String |
| SearchedAt | Long (timestamp) |

**Settings** (a single row)

| Attribute | Datatype |
| --- | --- |
| DefaultTicketTypeId | Int |
| EntriesPerPage | Int |
| IsDarkMode | Boolean (true = dark, false = light) |
| AccentColour | String (hex code) |

## Pages

### Search

The default page of the app. It lists journeys, meaning combinations of an origin and a destination. The list is split into pages using the "entries per page" setting, and the user can filter it by typing to find the journey they want. Journeys with no fare data show "Price unavailable".

Each journey has an expand menu showing every stop between the origin and destination. Tapping the body of a journey opens the Times page.

### Times

Specific to one combination of origin and destination. It shows all departure times for each day of the week, starting with the current day.

- Tapping the dropdown on a departure shows every stop between the origin and destination, with each stop's time.
- The user swipes to see the other days. Swiping left on Sunday goes around to Monday.
- Times and days that have already passed are greyed out but still viewable.
- The user can save or un-save the journey so it appears on the Saved page.

### Saved

Shows the next departure for every journey the user has saved.

- Tapping the dropdown on a departure shows every stop between the origin and destination, with each stop's time.
- Tapping a journey opens the Times page, where every other time is shown.
- Swiping a journey reveals options (like an email app): Un-save, See on Times page, and See on Map page.

### Recent

Shows the user's most recent searches in the same format as the Saved page.

- Tapping a journey opens the Times page.
- Swiping a journey reveals options: Save / Un-save, See on Times page and See on Map page.

### Map

Shows the journey on a map, plotted from the coordinates of each stop between the origin and destination.

### Settings

Lets the user change:

- The default ticket type
- The number of entries per page
- Light mode or dark mode
- The accent colour (a full rainbow of options)

# RailBerth

RailBerth helps you find train seats in pieces when a full seat from start to end is not available. It shows the route only. Booking is done on IRCTC.

## Live demo

https://railberth-production.up.railway.app/

## How it works

You enter a train number, a date and a class. The backend checks seat availability between major stations and uses a breadth first search to build up to three routes of at most four pieces each. Every piece is shown as a ticket card with a link to IRCTC.

## Tech stack

- Java 17 and Spring Boot 3.3
- Caffeine cache, so each station pair is checked only once for 30 minutes
- Plain HTML, CSS and JavaScript, served from the Spring Boot static folder
- English and Hindi interface, chosen from the menu bar

## Run it locally

1. Clone the repository.
2. Open it in Eclipse or IntelliJ as a Maven project.
3. Run RailBerthApplication.
4. Open http://localhost:8080 in your browser.

By default, the app runs in mock mode, so no API key is needed. Try train number 12301 with any date and class.

## Using real data

Set these environment variables to switch from mock data to a real railway API:

- RAIL_API_KEY: your API key
- RAIL_API_MOCK: false

The API calls live in RailApiService. Match the endpoint path and the status field name to the documentation of the provider you choose. Never commit your key to the repository.

## Good to know

- Seat data comes from a third-party API and is only an estimate. Always confirm on IRCTC.
- Many free API plans have a small monthly limit and may not include seat availability, so keep the cache on.
- With a split ticket, you may have to change seats along the way.

## Disclaimer

This is not the official IRCTC app and is not affiliated with Indian Railways or IRCTC. Booking is done on IRCTC. This project is for learning and personal use.

## Author

Niraj Kumar. Contact: nirajkumar9772@gmail.com

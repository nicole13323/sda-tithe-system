# SDA Tithe Management System: Front end (React + Vite)

React single-page app that talks to the Spring Boot API (`../tithe-backend`).

## Stack
React 18 (functional components, hooks), React Router, Axios, Recharts, react-i18next (English, Français, Kinyarwanda, Kiswahili), jsPDF (receipts).

## Run
1. Start the back end first (http://localhost:8080).
2. Install Node.js 18+.
3. In this folder:
   ```
   npm install
   npm run dev
   ```
4. Open http://localhost:5173
(Back end on another address? copy `.env.example` to `.env` and edit `VITE_API_URL`.)

## Demo script (good for your presentation and screenshots)
1. Log in as **Tithe Manager**: name `manager`, password `manager123`.
2. **Churches** tab: add a church (e.g. "Kigali Central SDA", password `church123`).
3. **Members** tab: add a member to that church, or register one from the login page (**New member?**).
4. **Cash payment** tab: record a cash tithe for a member and download the receipt.
5. Log out, log in as the **Member** (phone or email + password): **Pay tithe** with MoMo (use `0788123456`; a number ending in `0000` demonstrates a failed payment), then **My history** and download the PDF receipt.
6. Log in as the **Church** (church name + password): see Overview analytics, add/edit/delete members, and the weekly/monthly/yearly history.
7. Back as manager: **Overview** analytics (ranking, trend, methods), **My tithe**, **All payments**.
8. Switch language in the top bar at any time. The choice is remembered.

## Validation and feedback (rubric points)
- Client-side validation: required fields, phone format (07XXXXXXXX / +250), email, password length ≥ 6, amount ≥ 100 RWF.
- The server validates again; its error codes are translated into the current language.
- Success and error toasts for every operation.

## Structure
```
src/
  api.js            axios instance + JWT header
  context.jsx       auth + notifications
  i18n.js, locales/ en, fr, rw, sw
  panels.jsx        charts, history, members/churches CRUD, pay/cash forms
  pages/            Login, Register, Member/Church/Manager dashboards
```

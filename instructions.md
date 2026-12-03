# UI Redesign Instructions — Deloitte-Inspired Theme

## Goal

Redesign the **entire existing website UI** so every page feels consistent with a clean, modern, professional-services aesthetic inspired by Deloitte's visual identity.

This is a **visual redesign only**. Preserve the application's existing functionality, business logic, API contracts, routing, data flow, authentication, and integrations.

> Use this as a Deloitte-inspired palette for an internal/project UI. Do not claim the website is an official Deloitte product, and do not add Deloitte logos or trademarks unless they have been explicitly provided and approved for this project.

## 1. First inspect the project

Before changing code:

1. Inspect the repository structure, package files, framework, styling approach, and existing component library.
2. Identify **every route and page**, including nested routes, dashboards, forms, settings, authentication screens, empty states, loading states, and error/not-found pages.
3. Find shared layouts, navigation, headers, footers, reusable components, global styles, and theme variables.
4. Understand the current UI and note which components are shared across multiple pages.
5. Give a short implementation plan, then proceed with the redesign.

Do not assume the project uses a particular framework or CSS library. Follow the conventions already present. Avoid adding a large UI dependency just to change the theme.

## 2. Colour system

Use these colours consistently throughout the application:

| Role | Colour | HEX |
|---|---|---|
| Deloitte-inspired signature green | Green | `#86BC25` |
| Main text / dark surfaces | Black | `#000000` |
| Main page background | White | `#FFFFFF` |
| Soft surface background | Off-white | `#F7F8F6` |
| Light border / divider | Cool grey | `#D0D0CE` |
| Secondary text | Dark grey | `#53565A` |
| Muted text | Medium grey | `#75787B` |
| Deep green (optional, sparingly) | Deep green | `#046A38` |
| Blue accent (only if the product needs it) | Blue | `#0076A8` |

### Colour usage rules

- Keep the overall interface mostly white and light neutral.
- Use `#86BC25` as the recognizable accent: primary action buttons, selected navigation indicators, small highlights, focus accents, progress indicators, and important UI details.
- Do **not** make every card, section, or page green. Green should remain an accent so it has visual impact.
- Use black or dark grey for readable text. Never use the bright green for long paragraphs or small text on white.
- Use off-white and subtle grey surfaces to create hierarchy between the page, cards, panels, and inputs.
- Use consistent semantic colours for success, warning, error, and information states. Do not use Deloitte green as the only signal for every status.
- Check text/background contrast, especially for buttons, badges, disabled controls, and small labels.

## 3. Visual direction

Aim for a UI that feels:

- Professional, clean, confident, and trustworthy.
- Modern and minimal, without looking empty or unfinished.
- Consistent across all pages.
- Easy to scan, with clear headings and visual hierarchy.
- Spacious, with deliberate alignment and restrained decoration.

Prefer:
- A clear page title and a short supporting description where useful.
- Consistent content widths and page gutters.
- A spacing scale based on multiples of 4px or 8px.
- Subtle borders and very light shadows rather than heavy shadows.
- Moderate corner radii (roughly 8–12px for cards and inputs).
- Simple, consistent icons from the icon library already in the project.
- Clear hover, focus, active, selected, disabled, loading, and error states.

Avoid:
- Excessive gradients, glassmorphism, neon colours, and unnecessary animations.
- Huge rounded cards everywhere.
- Random colours that do not belong to the design system.
- Too many competing accent colours.
- Decorative elements that reduce readability or distract from the task.

## 4. Typography

Use the existing project's font setup if it is already suitable. Otherwise, use a clean sans-serif stack such as:

```css
font-family: "Open Sans", Arial, Helvetica, sans-serif;
```

Use a consistent type scale:
- Page heading: 28–36px, semibold or bold.
- Section heading: 20–24px, semibold.
- Card/subsection heading: 16–18px, semibold.
- Body text: 14–16px, regular.
- Helper text / metadata: 12–14px, regular.

Keep line-height comfortable. Do not use too many font weights or sizes on the same page.

## 5. Shared design system

Create or update a central theme layer using the project's existing styling method (CSS variables, theme configuration, design tokens, or equivalent). Avoid scattering raw hex values across components.

Suggested CSS variables, if the project uses CSS:

```css
:root {
  --color-brand-green: #86BC25;
  --color-black: #000000;
  --color-white: #FFFFFF;
  --color-page: #FFFFFF;
  --color-surface: #F7F8F6;
  --color-border: #D0D0CE;
  --color-text: #000000;
  --color-text-secondary: #53565A;
  --color-text-muted: #75787B;
  --color-green-deep: #046A38;
  --color-blue-accent: #0076A8;

  --radius-sm: 6px;
  --radius-md: 10px;
  --radius-lg: 12px;

  --shadow-card: 0 2px 8px rgba(0, 0, 0, 0.05);
}
```

Build or standardize reusable styles/components for:
- Primary, secondary, and destructive buttons.
- Text inputs, selects, textareas, checkboxes, and radio controls.
- Cards, panels, tables, and modal/dialog surfaces.
- Badges, status indicators, alerts, and tooltips.
- Page headers, breadcrumbs, tabs, and navigation.
- Loading skeletons, empty states, and error states.

Use the same tokens and component styles everywhere. If a shared component already exists, improve and reuse it rather than creating a duplicate.

## 6. Page-by-page redesign

Apply the design system to **every route**, not just the landing page or dashboard.

For each page:

1. Preserve all existing content, fields, actions, and functionality.
2. Improve layout, spacing, alignment, hierarchy, and readability.
3. Make buttons and interactive elements visually consistent.
4. Ensure tables, charts, forms, and data-heavy sections remain usable.
5. Add clear empty/loading/error states where the existing application already supports them or where they are needed to present existing flows properly.
6. Check that shared navigation and page layouts look consistent.
7. Do not remove a feature simply because it is difficult to style.

Pay particular attention to:
- Login, registration, and authentication-related pages.
- Main dashboard and all dashboard sub-pages.
- Create/edit/detail forms.
- Lists, tables, filters, and search results.
- Profile, settings, and account pages.
- Modals, dropdowns, toasts, and confirmation dialogs.
- 404/not-found and other error pages.

If a route is inaccessible without data or authentication, inspect its component and still update its UI.

## 7. Responsive behaviour

The redesigned UI must work on:
- Desktop and laptop screens.
- Tablets.
- Mobile screens.

Requirements:
- No horizontal overflow at common screen widths.
- Navigation should adapt appropriately to smaller screens.
- Cards and grids should stack cleanly on mobile.
- Tables should remain usable (for example, through responsive wrappers or an appropriate mobile layout).
- Forms and buttons should be easy to use with touch.
- Keep readable text sizes and sufficient spacing on small screens.

## 8. Accessibility and interaction

- Maintain semantic HTML and accessible labels.
- Ensure all interactive controls can be reached and used with a keyboard.
- Provide visible focus indicators.
- Do not communicate state using colour alone; include text or icons where appropriate.
- Maintain sufficient contrast.
- Respect reduced-motion preferences if animations are used.
- Make hover, focus, active, disabled, and loading states visually distinct.

## 9. Strict implementation boundaries

- **Do not change backend code, database schemas, API endpoints, request/response formats, or business rules.**
- Do not rename routes or change navigation destinations.
- Do not remove existing features, fields, buttons, validations, or permissions.
- Do not replace real data with mock data.
- Do not add hardcoded sample content to make a page look populated.
- Do not rewrite working functionality just to achieve a visual change.
- Do not introduce unnecessary dependencies.
- Keep existing project conventions and naming patterns.
- Do not overwrite environment files, secrets, or configuration unrelated to the UI.

If a visual improvement appears to require a functional change, leave the functionality untouched and choose a visual-only alternative.

## 10. Validation checklist

After implementation:

- [ ] Every route/page has been reviewed and themed.
- [ ] Shared header, sidebar, navigation, and footer are consistent.
- [ ] All buttons, forms, inputs, cards, tables, dialogs, and notifications follow the design system.
- [ ] No unrelated colours or inconsistent styling remain.
- [ ] Existing functionality and API interactions still work.
- [ ] No console errors or build/lint errors were introduced.
- [ ] Desktop, tablet, and mobile layouts have been checked.
- [ ] Keyboard focus and text contrast are usable.
- [ ] Loading, empty, error, and disabled states look intentional.

Run the project's existing build, lint, and test commands when available. Fix issues caused by the UI changes.

## 11. Final report

When finished, provide:

1. The routes/pages updated.
2. The shared theme tokens and reusable components created or changed.
3. Any responsive or accessibility improvements.
4. The build/test/lint commands run and their results.
5. Any pages you could not verify, with the reason.

**Priority:** Consistent visual quality across the entire application comes first. Make the smallest safe code changes needed to achieve the redesign while preserving all existing behaviour.

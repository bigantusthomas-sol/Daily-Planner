# Airbnb design language, as seen on Mobbin (iOS)

Purpose: extract the visual system (layout, type scale, spacing, radii, shadows, component shapes) to restyle Oya.
We copy the *system*, not the *brand*: no Airbnb logo, no Rausch pink as our brand colour, no Cereal font (licensed).

## Batch A: Explore, lists, cards
- Explore home (https://mobbin.com/screens/e6cad3f5-94c7-47a7-a4ff-ab951455076e): pure white background. Full-width pill search bar (~56px tall, radius fully round, soft large shadow, centred icon + "Start your search"). Category pills with icon + label, selected pill = light grey fill. Section headers ~22px semibold, black, sentence case, with a 32px round grey arrow button on the right. Cards: image radius ~20px, title 15px semibold, meta 14px grey, star rating inline.
- Search results (https://mobbin.com/screens/fca1741d-8901-4f82-8ef8-1d3fb0d45589): floating pill header with two-line centred text (title bold 15px + grey 13px subtitle), round 40px icon buttons either side. Filter chips: white, 1px light grey border, radius full, 14px text. Dismissible info card: white, radius 16, shadow, grey full-width secondary button ("Show featured hotels") with radius 12, background #F2F2F2.
- Experience list (https://mobbin.com/screens/f6ef9054-224d-4319-bb9d-1ae4b9d1bd95): H1 ~22px semibold left aligned; row = 120px square image (radius 16) + text stack; white badge pill on image ("Trending").
- Wishlist list (https://mobbin.com/screens/f9336244-41b4-46c3-80bc-a3749c31aa4f): grey "Add note" bar under card (#F7F7F7, radius 12); "Map" floating pill button, black with white text, centred above tab bar.
- Listing detail bottom (https://mobbin.com/screens/f1844799-974d-4ebb-a65c-1923b9c092be): hairline dividers (#EBEBEB) between sections, underlined text links in black ("Show more >"), sticky footer bar with left text block + right primary button (brand colour, radius 8-10, 48px).
- Tab bar (all): white, 5 items, thin outline icons, 10px labels, active = brand colour icon + label, no pill indicator. Hairline top border.

## Batch B: Sheets, dialogs, forms
- Price breakdown sheet (https://mobbin.com/screens/ef0e240d-a5d2-465c-bf1c-c34833b1a0c8): sheet radius ~24 top, centred 16px semibold title with X on the right, rows label left / value right, total row bold with underline.
- Search "Where?" (https://mobbin.com/screens/ead18293-e327-4fbd-b5ca-d87de116d6f2): stacked white cards radius 24 with big shadow over blurred grey bg. Active card expands with 26px bold title "Where?"; collapsed cards = one row, grey label left, black value right ("When — Add dates"). Footer: "Clear all" underlined text left, brand primary button right with icon.
- Stepper card (https://mobbin.com/screens/cf478ab4-1c1d-4c40-b64b-988ab356e61e): "Who?" rows with label left and round 32px - / + steppers (light grey fill) right, hairline dividers.
- Confirm sheet (https://mobbin.com/screens/e3595551-57ff-489e-b8e7-ae73e6f64484): centred 22px semibold title, centred grey body, black full-width primary (radius 10, 50px) + light grey secondary (#F2F2F2) underneath. Same in https://mobbin.com/screens/c3a2b2d1-772b-4e53-acae-1174bf8f4beb with a warning icon above.
- Edit profile (https://mobbin.com/screens/c9c39d8c-269c-4375-a5ee-2e99f7e52bf4): modal header centred title + round grey X (32px); list rows icon + grey placeholder text with hairline divider; black "Done" full-width at the bottom.
- Feature intro (https://mobbin.com/screens/c3a2b2d1-772b-4e53-acae-1174bf8f4beb): big 3D-style illustration top, 30px bold centred title, 17px grey body, black "Let's go" button, 12px footnote with underlined link.

## Extracted tokens (approximate, read from screenshots)
- Colour: background #FFFFFF; text #222222; secondary text #6A6A6A; hairline #EBEBEB / #DDDDDD; soft fill #F7F7F7 and #F2F2F2; black primary #222222. Brand colour used sparingly: one primary CTA per screen (booking) and active tab. Everything else is black/grey.
- Type: one geometric sans. Sizes 30/26/22 (titles, semibold-bold, tight tracking), 18 (section), 16 (body), 14 (meta), 12 (captions), 10 (tab labels). Weights 400/500/600/700.
- Radius: 8-12 buttons; 12 small cards and fills; 16-20 image cards; 24 sheets and floating cards; full for search pill, chips, round icon buttons.
- Shadow: large and soft, 0 6px 16px rgba(0,0,0,0.12) on floating search/cards; no shadow on list cards (image + text only).
- Spacing: 24px side margin; 32px between sections; 16px inside cards; 12px between chips.
- Lines: hairline 1px dividers inside lists instead of boxed cards.
- Icons: thin (1.5px) outline.
- Buttons: Primary (brand or black, white text, radius 8-10, 48-50px); Secondary (#F2F2F2 fill, black text); Tertiary (underlined black text link).

## How this maps to Oya
- Background goes white; cards stop being boxes and become rows with hairline dividers, except true floating elements (input pill, sheets).
- Oya's own accent replaces Rausch: deep green #14532D for one key action per screen + active tab. Amber stays only as an attention signal.
- Font: Plus Jakarta Sans (open, geometric, close in feel to Airbnb's) instead of Cereal.
- "Where / When / Who" stacked-card pattern → Quick Add ("What / When / Remind me").
- Confirm sheet pattern → snooze and follow-up.

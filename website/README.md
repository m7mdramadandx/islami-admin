# Islami website

Static marketing site for the Islami app (landing page, privacy policy, terms). Plain HTML/CSS/JS, no build step.

## Edit
- `assets/js/config.js`: contact email, store links, social links, privacy "last updated" date.
- `assets/js/i18n.js`: landing page text in English, Arabic and Urdu (every key must exist in all three).
- `privacy.html` / `terms.html`: legal text, one `<article data-lang-block="xx">` per language.
- Screenshots: put PNGs in `assets/img/screens/` and swap the icon inside each `.shot-frame` in `index.html` for an `<img>`.
- Links can force a language with `?lang=ar` or `?lang=ur` (handy for store listings).

## Preview
```sh
python -m http.server 5178 --directory website
```

## Deploy (Firebase Hosting, second site in `islami-ecc03`)
One-time setup:
```sh
firebase hosting:sites:create islami-app
firebase target:apply hosting site islami-app
firebase target:apply hosting admin islami-ecc03   # existing admin site
```
Then deploy with `firebase deploy --only hosting:site`. The admin dashboard deploys with `firebase deploy --only hosting:admin`.

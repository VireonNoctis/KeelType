# Getting started

- Status: full onboarding remains a target specification; basic Android IME enable/select flow is implemented
- Audience: Android phone, tablet and foldable users
- Last reviewed: 2026-12-20

This guide defines the first launch from installation to selecting KeelType as the active Android keyboard. Android owns the system screens and warning dialogs. Their labels and navigation differ by OS version and manufacturer.

## The setup path

![KeelType first-run setup](../assets/keeltype-onboarding.svg)

## Current build

The current native build provides a direct-input keyboard slice, not the complete onboarding journey described below. Open KeelType, select **Open keyboard settings**, enable KeelType in Android's list, return to the app, then select **Choose active keyboard** and choose KeelType in the system picker. The status on the KeelType screen is refreshed from Android's enabled-input-method list and current default input method.

Once active, open a text field in another app to use QWERTY, symbols, shift, space, backspace and editor actions. Numeric, phone, email and URL fields receive specialised key layouts. There is no prediction, autocorrect, personalisation or typing history in this build. Password and unknown fields do not expose surrounding editor text.

The remaining steps below describe the intended full setup and acceptance flow; they are not all implemented yet.


The goal is to get the user typing before introducing optional tools. Basic typing must not require an account, network access, payment, microphone, camera, contacts or location permissions.

### 1. Welcome and privacy

Explain in plain language:

- KeelType is free and works as an Android keyboard.
- Normal typing, installed dictionaries, correction and suggestions run locally.
- Personal data KeelType stores is encrypted on-device.
- Typed messages, passwords, composing text and raw keystrokes are not sent to KeelType infrastructure.
- Sync, voice, media search and writing tools are optional and have separate setup.
- The user can change keyboard or disable KeelType through Android settings at any time.

Primary action: **Set up KeelType**. Secondary actions: **Privacy details**, **Accessibility** and **Not now**. Dismissing setup must not leave the keyboard in a partially configured state.

### 2. Choose languages and layouts

Suggest the device language without silently locking it in. Let users add multiple languages, choose supported regional layouts/scripts, preview the key arrangement and long-press alternates, reorder languages and select a language-switch gesture or key.

A language is **Ready** only after its required local data is installed and verified. Optional language packs are downloaded only after the user requests installation. A failed pack must not remove an existing language or disable basic typing.

Primary action: **Continue with selected languages**.

### 3. Enable KeelType in Android settings

A third-party app cannot silently enable itself as the system keyboard. Explain this step and open Android's input-method settings page.

1. Launch the supported system input-method settings action.
2. Keep clear instructions in KeelType before handing off to Android.
3. The user manually enables **KeelType** in the available keyboard list.
4. Android may show its standard third-party keyboard warning. Never imitate, hide or dismiss that warning.
5. When the user returns, query Android's enabled input methods and update the status from the actual result. Merely opening settings does not complete this step.

If the settings action is unavailable or the manufacturer uses another route, provide a tested manual fallback:

- Open device **Settings** and search for **Keyboard**, **On-screen keyboard**, **Virtual keyboard** or **Manage keyboards**.
- Open the available/on-screen keyboard list.
- Enable **KeelType**.
- Return to the app.

Typical labels include **System → Languages & input → Virtual keyboard** on older releases and **System → Keyboard → On-screen keyboard** on newer releases. Some manufacturers use **General management → Keyboard list and default** or similarly named pages. These are examples, not universal paths.

### 4. Select KeelType as the active keyboard

Enabling makes a keyboard available; it does not necessarily select it.

1. Confirm Android reports KeelType as enabled.
2. Open Android's system input-method picker.
3. The user selects **KeelType** in the OS-owned picker.
4. On return, query the current input method and display the actual state.
5. If the user cancels or chooses another keyboard, keep setup incomplete and offer the action again without pressure.

Never try to write Android's protected default-input-method setting directly.

### 5. Verify basic typing

Use a disposable test screen with four clearly labelled test fields:

- **Text:** ordinary typing, candidates, shift, space and punctuation.
- **Email / URL:** editor-aware symbols and action key.
- **Numbers:** numeric layout and decimal entry.
- **Password:** secure layout, no context personalisation, learning or history.

The test screen must not save its content, transmit it, log it or learn from it. Provide **Clear test text** and a clear exit. Verify text commit, correction undo, cursor movement, editor actions and sensitive-field handling.

### 6. Finish the essentials

Offer, but do not force, a short review of default language, keyboard height, key size, number row, emoji/language key, sound, haptics, system/light/dark monochrome theme, suggestions, autocorrect and accessibility. Advanced preferences remain discoverable in Settings.

Primary action: **Start typing**.

### 7. Optional features after setup

| Feature | Entry point | Rule |
| --- | --- | --- |
| Voice input | Microphone action and Voice settings | Request microphone only when explicitly started. On-device recognition only; no silent cloud fallback. |
| Handwriting | Layout selector and language settings | Show only when a compatible recogniser and local pack are available. |
| Sign-to-text | Explicit accessibility/input tool | Camera starts only after user action; local model and visible active state; never background capture. |
| GIFs and stickers | Media panel | Only the explicit query is sent to the chosen provider. |
| Inline search | Search toolbar action | User enters a separate query and chooses the provider. Never reuse editor text. |
| Translation and writing tools | Dedicated panels | Local model packs only. Preview changes and require explicit insert/replace. |
| Device sync | Settings → Sync and devices | Optional pairing and recovery. Every personal-data payload is end-to-end encrypted. |

## If setup does not complete

- **KeelType is not listed:** confirm installation, reopen Android's keyboard settings and search for KeelType by name.
- **Enabled but not selected:** reopen the system input-method picker. Do not claim active status until Android confirms it.
- **Picker does not appear:** offer the device's manual **Default keyboard / Current keyboard** route.
- **Cannot type:** run content-free diagnostics for IME service state, OS version and error category. Never collect the focused editor contents.
- **Language pack fails:** retain installed layouts, verify the pack signature/hash and offer retry or removal of the incomplete pack.

Manufacturer-specific support steps must be versioned and physically tested before publication.

## Setup state model

- **Not started** — welcome not completed.
- **Languages selected** — one or more layouts chosen.
- **Enable required** — Android does not report KeelType as enabled.
- **Select required** — enabled but not the active input method.
- **Verify required** — active but the basic typing check is incomplete.
- **Ready** — Android confirms active selection and the basic typing check passed.
- **Optional setup** — a separate voice, media, handwriting, writing-tool or sync flow is open.

State is derived from Android and local app state. Users cannot manually mark a system action complete without the matching OS condition.

## Acceptance criteria

- Core setup can complete offline when baseline assets are present.
- No account is required.
- The user enables and selects the keyboard through Android-owned UI.
- KeelType verifies both results after returning from system screens.
- Cancellation and switching back never create a dead end.
- TalkBack, Switch Access, display scaling and reduced motion are supported.
- Test-field text is never persisted, learned, logged or transmitted.
- Optional permissions are requested only after the associated feature is started.

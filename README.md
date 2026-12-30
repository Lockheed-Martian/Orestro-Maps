<p align="center">
  <img src="docs/orestro-maps-icon.png" width="96" alt="Orestro Maps app icon">
</p>

# Orestro Maps

[Orestro Maps](https://orestro.com/orestro-maps/) is an **Apple Maps alternative for Android**. It’s a fork of [Vela Maps](https://github.com/PimpinPumpkin/Vela) with a new interface inspired by Apple Maps. Vela handles search, routing and turn-by-turn guidance. The search field and place details sit in a card you can reach with your thumb. Unfold your phone and the card moves to the left, leaving the rest of the screen for the map.

<p align="center">
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22org.atlasmap.android%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FLockheed-Martian%2FOrestro-Maps%22%2C%22author%22%3A%22Lockheed-Martian%22%2C%22name%22%3A%22Orestro%20Maps%22%7D"><img src="docs/badge_obtainium.png" width="190" alt="Get Orestro Maps on Obtainium"></a>
  <br>
  <strong><a href="https://github.com/Lockheed-Martian/Orestro-Maps/releases/download/v1.0.1/Orestro-Maps-1.0.1.apk">Download the 1.0.1 APK</a></strong> · <a href="https://github.com/Lockheed-Martian/Orestro-Maps/releases/tag/v1.0.1">Release notes</a> · <a href="docs/BUILDING.md">Build from source</a>
</p>

<p align="center">
  <img src="docs/screenshots/1.0.0/phone-city.webp" width="30%" alt="3D buildings in downtown San Francisco above the search field and nearby categories">
  &nbsp;
  <img src="docs/screenshots/1.0.0/phone-place.webp" width="30%" alt="Ferry Building hours, photos and directions in a floating place card">
  &nbsp;
  <img src="docs/screenshots/1.0.0/phone-guidance.webp" width="30%" alt="Turn-by-turn guidance on Sansome Street with a right turn ahead onto Clay Street">
</p>

## What’s new in 1.0.1

Scroll through a place’s reviews and **Overview**, **Reviews** and **Photos** stay pinned at the top of the card. The solid strip behind the tabs is gone in both light and dark mode.

## Exploring the map

Zoom in on an intersection and the traffic lines stay sharp. The glass controls update as you move the map. Tap **3D** on the [street map](docs/screenshots/1.0.0/phone-map.webp) to see raised buildings in areas with height data.

**Your lists** now opens in the floating map card. On an unfolded phone or tablet, **Search this area** stays clear of the card. In Android Auto, tap the list icon on the main map for destinations and nearby categories. [Full changelog](CHANGELOG.md)

## Getting around

Tap **Search Maps** to type an address, or pull up the card to browse nearby cafés, restaurants and gas stations. Tap a place to see its details. **Directions** lets you compare routes. **Go** starts guidance.

During a trip, tap the arrival time or pull up the card to see the next turns. Swipe across the turn panel to preview a maneuver, then tap it to return to live guidance. Tap the speaker to hear all directions, alerts only or nothing.

If you’re trying to find the right entrance, tap **Street View** or the **360°** preview where imagery is available. You can look around in Google Street View and still see which way you’re facing on the map below. Tap the compass to return the map to north up.

Drag the card down to see more of the map. If you use larger text, it makes room for extra rows of buttons.

<p align="center">
  <img src="docs/screenshots/1.0.0/fold-routes.webp" width="46%" alt="Three routes to the ferry terminal on an unfolded phone in dark mode">
  &nbsp;
  <img src="docs/screenshots/1.0.0/fold-guidance.webp" width="46%" alt="Night guidance on an unfolded phone with the next turn at upper left and trip details below">
</p>

[Place details on a foldable](docs/screenshots/1.0.0/fold-place.webp) · [Street View](docs/screenshots/1.0.0/phone-street.webp) · [Large text on a phone](docs/screenshots/1.0.0/phone-large.webp) · [Tablet layout](docs/screenshots/1.0.0/tablet-place.webp) · [Street View in dark mode](docs/screenshots/1.0.0/fold-street.webp)

## Install and update

### With Obtainium

On Android, tap the badge above and choose **Continue** to add Orestro Maps to [Obtainium](https://obtainium.imranr.dev/). You can then install the app and get updates from GitHub.

If your browser doesn’t open Obtainium, tap **Add** in Obtainium and paste `https://github.com/Lockheed-Martian/Orestro-Maps`.

### Direct APK download

1. On a device running **Android 8.0 or later**, download [Orestro-Maps-1.0.1.apk](https://github.com/Lockheed-Martian/Orestro-Maps/releases/download/v1.0.1/Orestro-Maps-1.0.1.apk). You can verify the file against [SHA256SUMS.txt](https://github.com/Lockheed-Martian/Orestro-Maps/releases/download/v1.0.1/SHA256SUMS.txt).
2. Open the file. If Android asks, allow your browser or file manager to install this app. You can turn that permission off afterward.
3. Choose **Install** or **Update**. On the first launch, choose which online services you want to use.

If you have an earlier Orestro Maps release, 1.0.0 Beta 1 or Atlas Map, choose **Update** to keep your saved places, offline maps and settings. Orestro Maps installs separately from Vela. If Android reports a signature conflict, back up your saved places before removing anything. [Build and signing details](docs/BUILDING.md)

## Maps and privacy

Orestro Maps is an independent Android project. It uses OpenStreetMap data and Vela’s providers. Apple doesn’t supply the maps or operate this app.

Online searches and directions can send your query, map area or trip endpoints to a provider such as Google. To change that, open **Settings → Privacy → Use Orestro Maps without Google**. Street View requires Google imagery. If you’ll be out of coverage, download the map and routing data for your region in advance. [What leaves your device](PRIVACY.md)

## Feedback

[Report a problem](https://github.com/Lockheed-Martian/Orestro-Maps/issues/new/choose) with your Android version, device model and the steps that led to it. For layout issues, mention your text size and which screen you used. Please hide home addresses and other personal details in screenshots.

[Contributing](CONTRIBUTING.md) · [Changelog](CHANGELOG.md)

## Credits and license

Orestro Maps builds on the work of [PimpinPumpkin and the Vela contributors](https://github.com/PimpinPumpkin/Vela). Map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright).

The project is licensed under the [GNU General Public License, version 3](LICENSE). Map data, imagery, fonts and third-party libraries have their own terms. See [credits and notices](docs/CREDITS.md) for the upstream revisions and attribution.

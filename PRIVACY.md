# Privacy in Orestro Maps

You can use Orestro Maps without creating an account. Saved places, history and settings live on the device. Online features still contact the services that provide them. A provider can see your IP address as well as the information in the request.

| When you use | Information a provider may receive |
| --- | --- |
| Online maps | The tiles for the area you’re looking at. The default map uses OpenFreeMap. |
| Search and autocomplete | Search text as you type and your location or the center of the map. When you’re looking at a distant area, the app can also request suggestions near you. |
| Directions | A starting point, destination and any stops. Traffic updates can send new requests during a trip. Expanding a transit trip can send the endpoints of each walk to the routing service. |
| Place details and Street View | A place identifier, coordinates or the panorama and image tiles you open. For reviews and popular times, Google Search may receive the place name and address or its Google ID, along with a session cookie. |
| Network checks and map updates | Orestro Maps can request configuration and map resources from GitHub. Tapping the offline globe checks whether the connection has returned. |
| Offline downloads | The regions and files you choose to download. |

Google can provide search, place information, directions and Street View. Your choices in the app affect which providers it contacts. You can switch on **Use Orestro Maps without Google** under **Settings → Privacy**. Check **Open shared Google Maps links** there as well if you want to prevent lookups of short links. Other map, routing and download services may still receive requests. An offline map download alone doesn’t turn off online features.

Orestro Maps uses the Vela provider code. See [Vela’s provider-by-provider description](https://github.com/PimpinPumpkin/Vela/blob/v0.5.4310/PRIVACY.md) for more detail. Vela’s app update instructions apply to Vela. Orestro Maps APK updates come from [this repository](https://github.com/Lockheed-Martian/Orestro-Maps/releases).

Issue reports are public. Before attaching a screenshot or log, remove addresses, coordinates, saved places, license plates and anything else you wouldn’t want posted on GitHub.

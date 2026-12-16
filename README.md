<h1 align="center">ReX</h1>

<p align="center">A port of <a href="https://github.com/crimera/piko">Piko</a>'s patches for the new X app to <a href="https://reseam.app">Reseam</a>.</p>

<p align="center">
  <a href="https://reseam.app/add/?url=https%3A%2F%2Fgithub.com%2Fsyrupderg%2FReX"><img src=".github/assets/add-to-reseam.svg" alt="Add to Reseam"></a>
</p>

[Piko](https://github.com/crimera/piko) patches X with Morphe. ReX brings its patches for the new X app to Reseam, rewritten as native Reseam patches. It builds on [Reseam Patches](https://git.reseam.app/reseam/patches), which already covered part of what Piko does, and adds a few patches of its own.

ReX is not an official Piko or Reseam project.

- **App:** X (`com.twitter.android`) **12.48.1-prod.01**
- **Patches:** 72: 19 ported from Piko, 3 new in ReX, and 50 from Reseam Patches

## Use

1. On your phone, install [Reseam Manager](https://reseam.app/download/), then tap **Add to Reseam** above. Before you accept, check that the key it shows is ReX's:

   ```text
   23f30623ec3af242f87d0b8a00a68e8807cca8617b40545b56e5cd9fa1d048c6
   ```

2. Pick X 12.48.1-prod.01 and the patches you want. All are on by default except **Import and export login**.
3. Patch and install. To update an X you already patched, sign it with the same key and install over it. Uninstalling X signs you out.

Most patches have settings in X, under **Reseam Settings** in the side menu.

## Patches

### Ported from Piko

| Patch | What it does |
| --- | --- |
| Filter For You by topic | Shows only the topics you pick in For You. |
| Hide Home tabs bar | Hides the bar with the For You, Following and pinned tabs. |
| Reopen pinned tab | Opens Home on the pinned list, topic or community you viewed last. |
| Keep crash log | Writes down why X crashed, so you can save it and report it. |
| Log server errors | Keeps the last errors from X, so you can copy them. |
| Disable video player scrolling | Stops swipes up and down from opening another video. |
| Hide navigation bar on scroll | Hides the navigation bar while you scroll down. |
| Add bookmark folders | Sorts posts into folders kept on your device, without Premium. |
| Customize post buttons | Hides buttons under posts, such as reply, repost, like or share. |
| Customize post menu | Hides items from the menu of a post. |
| Hide AI-generated posts | Hides posts marked as AI by their author or by X. |
| Hide posts by keyword | Hides posts with words or phrases you choose. |
| Hide posts by verified accounts | Hides posts by Premium, business or government accounts, except the ones you keep. |
| Show post data | Shows the data behind a post when you hold its repost button. |
| Default profile sort | Opens the posts on a profile by latest or popular. |
| Disable blur effects | Replaces blurred backgrounds with plain ones. |
| Hide author actions | Hides the follow and message buttons on an open post. |
| Hide post dividers | Hides the lines between posts. |
| Hide reply bar | Hides the reply bar at the bottom of an open post. |

### New in ReX

| Patch | What it does |
| --- | --- |
| Show photos and videos together | Brings back the Media tab on profiles, with only photos or only videos still a tap away. |
| Show profile videos full size | Shows the videos on a profile as full posts instead of small thumbnails. |
| Hide replies in profile media | Leaves replies out of a profile's photos and videos, with a switch for each account in its menu. |

In **Hide replies in profile media**, replies an account makes to itself stay visible unless you choose to hide every reply.

### From Reseam Patches

#### Home and timelines

| Patch | What it does |
| --- | --- |
| Customize Home tabs | Hides the For You, Following and Add tabs. |
| Default to Following | Opens Following and stays there. |
| Disable Home tab swipe | Stops swipes from switching Home tabs. |
| Hide Live bar | Hides the Live bar above Home and, if you choose, live rings on avatars. |
| Topic snooze length | Lets you snooze topics in For You for longer than a day. |
| Default reply sort | Sorts replies the way you choose. |
| Disable automatic refresh | Stops timelines from loading new posts by themselves when you come back to X. |
| Hide compose button | Hides the floating compose button. |
| Hide Discover more | Hides the Discover more posts under a post's replies. |
| Hide new posts banner | Hides the new posts banner at the top of timelines. |
| Hide post metrics | Hides the counts on posts. The buttons keep working. |
| Hide recommendations | Hides Who to follow, Subscribe to and Communities to join. |
| Hide sensitive posts | Hides posts X marks as sensitive, such as adult content or violence. |
| Hide Videos for you | Hides the Videos for you carousel in timelines. |
| Restore timeline position | Opens Home where you left off, even after X restarts. |
| Show poll results | Shows poll results before you vote. |
| Show withheld posts | Shows posts and profiles withheld in your country. |

#### Posts, media and translations

| Patch | What it does |
| --- | --- |
| Show AI labels | Labels posts as human or AI using a detector that sees the posts it checks, and shares results through Reseam. |
| Double-tap seek | Sets how far a double tap on a video jumps. |
| Download button | Adds a download button to posts with photos, GIFs or videos. |
| Download videos | Downloads every video in its original file, without a watermark. |
| Hide media menu items | Hides chosen options in the menu you get by holding a photo, GIF or video. |
| Save all media | Offers to save all the media of a post when you save one. |
| Save media | Saves photos, videos and GIFs to a folder you choose, named after their post. |
| Show sensitive media | Shows sensitive media without the blur or warning. |
| Translate posts | Lets you choose who translates posts, or turn translations off. |

#### Profile

| Patch | What it does |
| --- | --- |
| Customize profile tabs | Hides chosen profile tabs, such as Highlights and Likes. |
| Default media tab | Opens a profile's Media tab on Photos or Videos. |

#### Explore and Grok

| Patch | What it does |
| --- | --- |
| Customize Explore | Hides Grok stories, trends, Posts for you and chosen Explore tabs. |
| Hide Grok | Hides the Grok tab and the Grok buttons across the app. |

#### Navigation and look

| Patch | What it does |
| --- | --- |
| Customize navigation bar | Reorders, hides and replaces the tabs of the navigation bar. |
| Glass navigation bar | Shows X's translucent glass navigation bar, which X otherwise turns on only for some accounts. |
| Hide drawer items | Hides chosen rows of the drawer, such as Premium, Money and Spaces. |
| Phone layout on large screens | Keeps the navigation bar at the bottom on tablets and unfolded phones, as on a phone. |
| Custom font | Shows the app in the system font or a font file you choose. |
| Themes | Brings back the Dim theme and Twitter branding, and adds accent colors. |

#### Ads, Premium and privacy

| Patch | What it does |
| --- | --- |
| Hide ads | Hides promoted posts and Google ads in timelines. |
| Hide notification prompts | Hides the prompts to turn on notifications. |
| Hide Premium upsells | Hides Premium offers, Get Verified prompts and the paywall at launch. |
| Hide promotion prompts | Hides the Boost and Promote prompts on your posts. |
| Unlock Premium | Unlocks Premium options the app checks itself, such as app icons and colors. |
| Block ad tracking | Stops the installed-apps report and turns off ad tracking. |

#### Links and sharing

| Patch | What it does |
| --- | --- |
| Open mirror links in the app | Opens fixvx.com, vxtwitter.com and similar links in the app. |
| Open full links | Opens a link's destination instead of going through t.co. |
| Open post links | Opens a post link on the post instead of over the For You timeline. |
| Clean share links | Removes tracking from the links you share, can keep them working after a username change, and can share posts through an embed-friendly host. |

#### Settings and login

| Patch | What it does |
| --- | --- |
| Reseam drawer entry | Adds Reseam Settings under Settings and privacy in the drawer. |
| Reseam settings entry | Adds Reseam Settings to X's Settings and privacy. |
| Feature flag overrides | Sets X's feature switches to values you choose. |
| Import and export login | Copies your login to the clipboard and lets you sign in by pasting one. |

### Not in ReX

- **Gallery profile Photos tab:** ReX shows photos and videos together in the Media tab instead.
- **Clone** and **Disable Play Store updates:** `rex.reseam` has no patch for either.
- Piko's patches for Instagram and the old Twitter app.

## Build

You need:

- JDK 17, and the Android SDK with `ANDROID_HOME` set.
- The `reseam` CLI at the version of the `app.reseam.workspace` plugin in `settings.gradle.kts`, on `PATH` or in `RESEAM_BIN`.
- A signing key: `reseam bundle keygen --out ~/.reseam/bundle-signing.key`.

```shell
./gradlew bundle
```

This writes `build/reseam/rex.reseam`. Try it on an APK, trusting your own key:

```shell
reseam patch app.apk --bundle build/reseam/rex.reseam --trust <your public key>
```

The patches are in `apps/x/patch`, the code they add to X is in `apps/x/extensions`, and their settings are in `apps/x/settings`. `shared/` holds Reseam code the X patches use, such as the settings screen.

## Credits

- **[Piko](https://github.com/crimera/piko)**, by crimera and contributors: the project ReX ports, and the source of the patches listed under [Ported from Piko](#ported-from-piko).
- **[Reseam](https://reseam.app)** and its contributors: the patching engine, and the patches ReX builds on.

## License

AGPL-3.0-or-later, with additional terms under section 7 in [NOTICE](NOTICE). Code ported from Piko stays under GPL-3.0 without those terms, and Piko's notice is kept in [NOTICE](NOTICE). Some files carry other licenses; see `REUSE.toml` and `LICENSES/`.

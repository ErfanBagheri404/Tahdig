# Skin photography — licence and source list

Every photo bundled in `app/src/main/res/drawable-nodpi/` is real food photography
from Wikimedia Commons. Nothing is AI-generated, stock-grabbed or a gradient
placeholder. Each file was downloaded from the Wikimedia thumbnail service,
cropped to a 4:3 frame at 1200×900 for consistent card/hero crops.

Licences: CC0 (public-domain dedication), CC BY 2.0 / 4.0 (attribution),
CC BY-SA 3.0 / 4.0 (attribution + share-alike). Attribution below is also
sufficient for the CC BY / BY-SA requirement; modifications are limited to
downscaling and centre-cropping to 4:3.

| App file | Dish (seed id) | Original Commons file | Author | Licence | Source page |
|---|---|---|---|---|---|
| `dish_ghormeh_sabzi.jpg` | قورمه‌سبزی (1) | `Ghormeh Sabzi.JPG` | Amin Majidi | CC0 | https://commons.wikimedia.org/wiki/File:Ghormeh_Sabzi.JPG |
| `dish_fesenjan.jpg` | فسنجان (2) | `Khoresht-e fesenjan.jpg` | stringparts | CC BY 2.0 | https://commons.wikimedia.org/wiki/File:Khoresht-e_fesenjan.jpg |
| `dish_gheymeh.jpg` | قیمه (3) | `Gheyme.jpg` | Diako1971 | CC BY-SA 4.0 | https://commons.wikimedia.org/wiki/File:Gheyme.jpg |
| `dish_zereshk_polo.jpg` | زرشک‌پلو با مرغ (49) | `Chicken kebab with zereshk polo.jpg` | Ser Amantio di Nicolao | CC BY-SA 3.0 | https://commons.wikimedia.org/wiki/File:Chicken_kebab_with_zereshk_polo.jpg |
| `dish_baghali_polo.jpg` | باقالی‌پلو با ماهیچه (50) | `Baghala polo.jpg` | مانفی | CC BY-SA 4.0 | https://commons.wikimedia.org/wiki/File:Baghala_polo.jpg |
| `dish_tahchin.jpg` | ته‌چین مرغ (57) | `Making Tahchin.jpg` | Roozitaa | CC BY-SA 4.0 | https://commons.wikimedia.org/wiki/File:Making_Tahchin.jpg |
| `dish_koobideh.jpg` | کباب کوبیده (89) | `Kabab koobideh 2012.10.jpg` | Roozitaa | CC BY-SA 3.0 | https://commons.wikimedia.org/wiki/File:Kabab_koobideh_2012.10.jpg |
| `dish_joojeh_kabab.jpg` | جوجه‌کباب (90) | `Joojeh-kabab.JPG` | Nasser-sadeghi | CC BY-SA 4.0 | https://commons.wikimedia.org/wiki/File:Joojeh-kabab.JPG |
| `dish_ash_reshteh.jpg` | آش رشته (109) | `Ash Reshteh.JPG` | AilinParsa | CC BY-SA 3.0 | https://commons.wikimedia.org/wiki/File:Ash_Reshteh.JPG |
| `dish_abgoosht.jpg` | آبگوشت (168) | `Abgoosht dizi.jpg` | مانفی | CC BY-SA 4.0 | https://commons.wikimedia.org/wiki/File:Abgoosht_dizi.jpg |
| `dish_kashk_bademjan.jpg` | کشک بادمجان (252) | `Kashk-o Bademjan.jpg` | Rka11111 | CC BY-SA 3.0 | https://commons.wikimedia.org/wiki/File:Kashk-o_Bademjan.jpg |
| `dish_sangak.jpg` | نان سنگک (270) | `Sangak 17.jpg` | Fatemeh Abedi | CC BY 4.0 | https://commons.wikimedia.org/wiki/File:Sangak_17.jpg |

## What is *not* covered yet

- These 12 dishes are the only catalogue entries with a bundled licensed photo.
  The app has 1,331 seeded dishes: photo-led rails (Home hero / «دوباره بپز» /
  suggestion) deliberately pick only from the photo-backed set, and the other
  screens still fall back to the existing remote seed image or category glyph.
- There are no per-step photos. Cook mode shows the dish photo as an
  atmospheric header only; step-level photography needs its own licensed set.
- Licences were read from the Commons API (`extmetadata.LicenseShortName`) at
  download time. For CC BY-SA files, any redistribution of the modified image
  must keep the same licence and this attribution table.

# Third-party code

## Hesab — MIT

[Abolfazlrwm/hesab](https://github.com/Abolfazlrwm/hesab), Copyright (c) 2026 Abolfazl Ranjbaran.

#30 adapted patterns from Hesab; it is not a dependency and no Hesab code is
compiled from their repository. The files that carry the adapted work:

- `app/src/main/java/com/erfanbagheri/tahdig/util/JalaliDate.kt` — month names,
  «۱۷ آذر ۱۴۰۵» formatting, reverse conversion, the month type and the
  day/month grouping follow `domain/JalaliCalendar.kt` (whose conversions in
  turn use the jalaali-js algorithm).
- `app/src/main/java/com/erfanbagheri/tahdig/util/LibraryMerge.kt` — the
  merge-restore rule from `data/TransactionRepository.kt` (`importBackup`:
  insert missing rows only, never overwrite local edits), applied to
  `tahdig.db` and its prefs XML.
- `.github/scripts/check-permissions.sh` — per-APK `aapt2 dump permissions`
  check against an explicit expected list, from Hesab's script of the same
  name.

```
MIT License

Copyright (c) 2026 Abolfazl Ranjbaran

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

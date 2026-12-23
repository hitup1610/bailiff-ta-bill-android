# કોર્ટ બેલીફ T.A. બિલ — Android APK પ્રોજેક્ટ

આ સંપૂર્ણ અલગ Android પ્રોજેક્ટ ફોલ્ડર છે (`E:\Bailiff_Android_App`).
તમારું જૂનું `e:\payrollhitesh` ફોલ્ડર બિલકુલ ટચ કરવામાં આવ્યું નથી.

## આ APK માં શું સામેલ છે?
- **100% ઓફલાઈન HTML + JS + Tailwind + PDF લાઇબ્રેરીઓ** એપની અંદર જ (`assets/www/vendor/`) સમાવેલ છે.
- **Google Sheet લાઈવ ઓનલાઈન સિંક** (ઇન્ટરનેટ હોય ત્યારે બિલ સેવ/સિંક/ડિલીટ).
- **નેટિવ Android પ્રિન્ટ સપોર્ટ**:
  - **બધા 5 પેજ પ્રિન્ટ**: P1, P3, P4, P5 **Portrait** અને P2 **Landscape** માં સાચી સાઈઝ સાથે 5-પેજ PDF બનાવી સીધું Android Print Dialog ખોલે છે.
  - **Landscape (Page 2)** અને **ચાલુ પેજ પ્રિન્ટ**: સીધું Android PrintManager ખોલે છે.
- **📤 PDF શેર / સેવ બટન**: 5-પેજ PDF બનાવી સીધું WhatsApp / Email / Google Drive / File Manager માં શેર અથવા સેવ કરી શકાય છે.
- **Google Drive PDF લિંક્સ** મોબાઈલના બ્રાઉઝર/Drive એપમાં ખુલે છે.
- **Alert / Confirm / Back button** નેટિવ Android ડાયલોગ સાથે કામ કરે છે.

---

## GitHub Actions થી ફ્રી APK બનાવવાની રીત (૨–૩ મિનિટ)

### પગલું ૧: નવી GitHub Repository બનાવો
1. [github.com](https://github.com) ખોલો અને **New repository** બનાવો.
2. નામ આપો: `bailiff-ta-bill-android` (Public અથવા Private કોઈપણ ચાલશે).

### પગલું ૨: આ ફોલ્ડરની બધી ફાઈલો અપલોડ કરો
> **ખાસ ધ્યાન:** `.github` ફોલ્ડર hidden હોય છે, તેથી **GitHub Desktop** અથવા `git` થી push કરવું સૌથી સરળ છે.

**રીત A (સૌથી સરળ - GitHub Desktop):**
1. GitHub Desktop ખોલો → **File → Add Local Repository** → `E:\Bailiff_Android_App` પસંદ કરો → **Create repository** (જો પૂછે તો) → **Publish repository** દબાવો.

**રીત B (GitHub વેબસાઈટ પરથી):**
1. Repository માં **uploading an existing file** દબાવી `E:\Bailiff_Android_App` માંની બધી ફાઈલો અને `app/` ફોલ્ડર અપલોડ કરો.
2. ત્યારબાદ **Add file → Create new file** દબાવો.
3. ફાઈલનું નામ લખો: `.github/workflows/build-apk.yml`
4. અહીંથી `.github/workflows/build-apk.yml` ની અંદરનો કોડ કોપી-પેસ્ટ કરી **Commit changes** દબાવો.

### પગલું ૩: APK ડાઉનલોડ કરો
1. GitHub Repository માં ઉપર **Actions** ટેબ પર ક્લિક કરો.
2. **Build Bailiff T.A. Bill APK** રન થશે (આશરે 2–3 મિનિટ લાગશે, લીલું ✅ ટિક આવશે).
3. તે રન પર ક્લિક કરો → નીચે **Artifacts** વિભાગમાં **`Bailiff-TA-Bill-APK`** પર ક્લિક કરી ZIP ડાઉનલોડ કરો.
4. ZIP અનઝિપ કરશો એટલે **`Bailiff-TA-Bill.apk`** મળી જશે.
5. મોબાઈલમાં ઇન્સ્ટોલ કરો (`Allow from this source` ચાલુ કરી) — થઈ ગયું!

---

## ભવિષ્યમાં HTML અપડેટ કરવી હોય તો
ફક્ત `app/src/main/assets/www/index.html` અપડેટ કરી GitHub પર push કરશો એટલે નવી APK આપોઆપ બની જશે.

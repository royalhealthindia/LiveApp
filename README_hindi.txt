APK बनाने के स्टेप (PC पर कुछ इंस्टॉल नहीं करना)

1. github.com पर मुफ़्त अकाउंट बनाएँ।
2. New repository बनाएँ (नाम: LiveApp, Public या Private दोनों चलेंगे)।
3. "uploading an existing file" पर क्लिक करें, और इस ज़िप को खोलकर उसके अंदर की सारी फ़ाइलें/फ़ोल्डर (app, build.gradle, settings.gradle, gradle.properties, .gitignore) खींचकर डालें। Commit करें।
4. ज़रूरी: .github वाला फ़ोल्डर कई बार अपलोड में छूट जाता है। इसलिए Add file -> Create new file पर जाकर नाम में लिखें:
   .github/workflows/build.yml
   और build.yml की पूरी सामग्री उसमें चिपका दें। Commit करें।
5. ऊपर Actions टैब खोलें। "Build APK" चलता दिखेगा (3 से 8 मिनट)।
6. हरा निशान आने पर उस रन पर क्लिक करें, नीचे Artifacts में MeriLive-APK डाउनलोड करें, ज़िप खोलकर app-debug.apk फोन में डालें और इंस्टॉल करें (अज्ञात स्रोत की अनुमति देनी होगी)।
7. एरर आए (लाल निशान) तो रन खोलकर एरर का टेक्स्ट कॉपी करके मुझे भेजें।

Facebook पर लाइव:
Facebook -> Live Producer -> "Streaming software" चुनें -> Server URL और Stream Key कॉपी करके ऐप में डालें -> ऐप में "लाइव शुरू करें" दबाएँ -> फिर Facebook पर "Go Live" दबाएँ।

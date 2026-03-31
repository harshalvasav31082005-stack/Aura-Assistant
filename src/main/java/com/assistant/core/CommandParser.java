package com.assistant.core;

public class CommandParser {

    private final ActionExecutor executor;

    // Callback for language switching (wired to MainFrame.switchLanguage)
    public interface LanguageSwitchCallback {
        void onSwitch(String language);
    }

    private LanguageSwitchCallback langCallback;

    public CommandParser(ActionExecutor executor) {
        this.executor = executor;
    }

    public void setLanguageSwitchCallback(LanguageSwitchCallback callback) {
        this.langCallback = callback;
    }

    /**
     * Maps recognized speech text to actions. Supports English basics.
     * Can be expanded for Hindi/Telugu phonetic matching.
     */
    public void parseAndExecute(String command) {
        command = command.toLowerCase().trim();

        if (command.isEmpty()) {
            return;
        }

        // --- Language Switching (Multi-lingual support) ---
        if (command.startsWith("switch to ")) {
            String language = command.substring(10).trim();
            if (langCallback != null) langCallback.onSwitch(language);
            return;
        } else if (command.contains("बदलो") || command.contains("में बदलो") || command.contains("మార్చు")) {
            // Hindi: "हिंदी में बदलो", "तेलुगु में बदलो", "अंग्रेजी में बदलो"
            // Telugu: "తెలుగులో మార్చు" (Note: 'లో' often suffix, basic substring search)
            if (command.contains("english") || command.contains("अंग्रेजी") || command.contains("ఆంగ్లం")) {
                if (langCallback != null) langCallback.onSwitch("english");
            } else if (command.contains("hindi") || command.contains("हिंदी") || command.contains("హిందీ")) {
                if (langCallback != null) langCallback.onSwitch("hindi");
            } else if (command.contains("telugu") || command.contains("तेलुगु") || command.contains("తెలుగు")) {
                if (langCallback != null) langCallback.onSwitch("telugu");
            }
            return;
        }

        // --- Greetings & Conversational ---
        if (command.contains("नमस्ते") || command.contains("नमस्कार") || command.contains("hello") || 
            command.contains("hello") || command.contains("హలో") || command.contains("నమస్కారం") || 
            command.contains("सुप्रभात") || command.contains("శుభోదయం")) {
            executor.callback.onResponse("Namaste! Namaskaram! Hello! How can I help you today?");
            return;
        } else if (command.contains("कैसे हो") || command.contains("क्या हाल है") || 
                   command.contains("ఎలా ఉన్నావు") || command.contains("ఏం చేస్తున్నావు")) {
            executor.callback.onResponse("I am doing great! Thank you for asking. How are you? మేం బాగున్నాము, మీరు ఎలా ఉన్నారు?");
            return;
        } else if (command.contains("तुम कौन हो") || command.contains("अपना नाम बताओ") || 
                   command.contains("నువ్వు ఎవరు") || command.contains("నీ పేరు ఏమిటి")) {
            executor.callback.onResponse("I am your AI Voice Assistant. मैं आपका सहायक हूँ। నేను మీ సహాయకుడిని.");
            return;
        } else if (command.contains("धन्यवाद") || command.contains("शुक्रिया") || 
                   command.contains("thanks") || command.contains("ధన్యవాదాలు") || command.contains("కృతజ్ఞతలు")) {
            executor.callback.onResponse("You're very welcome! आपका स्वागत है! మీకు స్వాగతం!");
            return;
        } else if (command.contains("मदद") || command.contains("सहायता") || 
                   command.contains("help") || command.contains("సహాయం")) {
            executor.callback.onResponse("I can help you open apps, search files, tell jokes, and more! Just ask me to 'open chrome' or 'tell a joke'.");
            return;
        }

        // --- Application Launching ---
        // Trigger words for 'launch/open'
        String[] triggerWords = {
            "open ", "खोलो ", "चलाओ ", "ओपन करो ", "सुरु करो ", "initiate ", 
            "launch ", "ఓపెన్ ", "తెరువు ", "ప్రారంభించు ", "స్టార్ట్ ", "షూరు చేయి "
        };
        String appName = "";
        for (String trigger : triggerWords) {
            if (command.contains(trigger)) {
                appName = command.substring(command.indexOf(trigger) + trigger.length()).trim();
                break;
            }
        }
        
        if (!appName.isEmpty()) {
            executor.openApplication(appName);
            return;
        }
        
        // Direct App & Folder Keywords (Flexible matching for direct mentions without 'open')
        if (command.contains("chrome") || command.contains("browser") || command.contains("google") || 
            command.contains("क्रोम") || command.contains("ब्राउज़र") || command.contains("गूगल") ||
            command.contains("క్రోమ్") || command.contains("బ్రౌజర్") || command.contains("గూగుల్")) {
            executor.openApplication("chrome");
        } else if (command.contains("edge") || command.contains("एज") || command.contains("ఎడ్జ్")) {
            executor.openApplication("edge");
        } else if (command.contains("whatsapp") || command.contains("व्हाट्सएप") || command.contains("వాట్సాప్") || 
                   command.contains("what's app")) {
            executor.openApplication("whatsapp");
        } else if (command.contains("notepad") || command.contains("editor") || 
                   command.contains("नोटपैड") || command.contains("लिखो") || command.contains("संपादक") ||
                   command.contains("నోట్ప్యాడ్") || command.contains("నోట్‌ప్యాడ్") || command.contains("రాయు")) {
            executor.openApplication("notepad");
        } else if (command.contains("calculator") || command.contains("calc") || command.contains("math") || 
                   command.contains("कैल्कुलेटर") || command.contains("गणक") || command.contains("हिसाब") ||
                   command.contains("క్యాలిక్యులేటర్") || command.contains("లెక్కలు")) {
            executor.openApplication("calc");
        } else if (command.contains("paint") || command.contains("draw") || 
                   command.contains("पेंट") || command.contains("चित्रकारी") || 
                   command.contains("పెయింట్") || command.contains("చిత్రం")) {
            executor.openApplication("mspaint");
        } else if (command.contains("excel") || command.contains("spreadsheet") || 
                   command.contains("एक्सेल") || command.contains("तालिका") ||
                   command.contains("ఎక్సెల్") || command.contains("పట్టిక")) {
            executor.openApplication("excel");
        } else if (command.contains("word") || command.contains("winword") || 
                   command.contains("वर्ड") || command.contains("వర్డ్")) {
            executor.openApplication("winword");
        } 
        
        // Folders Section
        else if (command.contains("documents") || command.contains("दस्तावेज़") || command.contains("పత్రాలు")) {
            executor.openApplication("documents");
        } else if (command.contains("downloads") || command.contains("डाउनलोड") || command.contains("డౌన్‌లోడ్లు")) {
            executor.openApplication("downloads");
        } else if (command.contains("pictures") || command.contains("फोटो") || command.contains("చిత్రాలు")) {
            executor.openApplication("pictures");
        } else if (command.contains("videos") || command.contains("विडियो") || command.contains("వీడియోలు")) {
            executor.openApplication("videos");
        } else if (command.contains("control panel") || command.contains("कंट्रोल पैनल")) {
            executor.openApplication("control panel");
        } else if (command.contains("settings") || command.contains("सेटिंग") || command.contains("సెట్టింగులు")) {
            executor.openApplication("settings");
        }

        // --- System Status ---
        else if (command.contains("status") || command.contains("cpu") || command.contains("ram") || 
                 command.contains("स्थिति") || command.contains("सिस्टम") || command.contains("कैसा है") || 
                 command.contains("సిస్టమ్") || command.contains("స్థితి") || command.contains("ఎలా ఉంది")) {
            executor.reportSystemStatus();
        }

        // --- File Search ---
        else if (command.contains("find") || command.contains("search") || command.contains("file") || 
                 command.contains("फाइल") || command.contains("खोजो") || command.contains("ढूँढो") ||
                 command.contains("ఫైల్") || command.contains("వెతుకు")) {
            String fileName = command.replace("find", "").replace("search", "").replace("file", "")
                                     .replace("फाइल", "").replace("खोजो", "").replace("location", "")
                                     .replace("ढूँढो", "").replace("ఫైల్", "").replace("వెతుకు", "").trim();
            if (!fileName.isEmpty()) {
                executor.searchFileLocation(fileName);
            }
        }

        // --- Fun / Utility ---
        else if (command.contains("joke") || command.contains("चुटकुला") || command.contains("कहानी") ||
                 command.contains("జోక్") || command.contains("చుట్కులే") || command.contains("కథ చెప్పు")) {
            executor.tellJoke();
        } else if (command.contains("time") || command.contains("समय") || command.contains("कितने बजे") || 
                   command.contains("సమయం")) {
            executor.tellTime();
        } else if (command.contains("weather") || command.contains("मौसम") || command.contains("వాతావరణం")) {
            executor.callback.onResponse("I can't check the live weather yet, but it looks like a great day to use this assistant! मौसम अच्छा लग रहा है!");
        }

        // --- Dismissal / Exit ---
        else if (command.contains("bye") || command.contains("exit") || 
                 command.contains("बाय") || command.contains("अलविदा") || command.contains("बंद करो") ||
                 command.contains("బై") || command.contains("సెలవు") || command.contains("ఆపు")) {
            executor.callback.onResponse("Goodbye! Have a great day! फिर मिलेंगे! మళ్ళీ కలుద్దాం!");
        }

        // --- Web Search (Online Fallback) ---
        else if (command.startsWith("search web for ") || command.startsWith("google ")) {
            String query = command.replace("search web for ", "").replace("google ", "").trim();
            executor.performWebSearch(query);
        }

        // --- Unrecognized ---
        else {
            executor.callback.onResponse("I'm sorry, I don't know how to handle: '" + command + "' yet.");
        }
    }
}

package com.napoleon.buddy;

import java.util.Random;

public class LocalCodeFixer {
    private static final Random RNG = new Random();

    private static final String[] ROASTS = {
        "يا إلهي! حتى جيشي في روسيا كان أنظم من أقواسك.",
        "نسيت حرفاً؟ ممتاز، الآن الكود يملك عنصر مفاجأة مثل واترلو.",
        "صححت لك السطر، لا تشكرني... فقط لا تعاود الكرة.",
        "المدفعية جاهزة، لكن أصابعك تحتاج تدريباً قبل المعركة القادمة."
    };

    public static String fixCode(String code, String lang) {
        if (code == null || code.trim().isEmpty()) return "";
        String out = code.replace("\r\n", "\n");

        out = out.replace("pritn(", "print(")
                 .replace("improt ", "import ")
                 .replace("functon ", "function ")
                 .replace("Write-HOst", "Write-Host")
                 .replace("Get-ChilItem", "Get-ChildItem")
                 .replace("cosole.log", "console.log")
                 .replace("conosle.log", "console.log");

        out = balancePair(out, '(', ')');
        out = balancePair(out, '[', ']');
        out = balancePair(out, '{', '}');

        String l = lang == null ? "" : lang.toLowerCase();
        if (l.equals("js") || l.equals("c") || l.equals("cpp") || l.equals("java")) {
            String[] lines = out.split("\n");
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];
                String trimmed = line.trim();
                if (!trimmed.isEmpty()
                        && !trimmed.endsWith(";")
                        && !trimmed.endsWith("{")
                        && !trimmed.endsWith("}")
                        && !trimmed.startsWith("//")
                        && !trimmed.startsWith("#")
                        && !trimmed.startsWith("import ")
                        && !trimmed.startsWith("package ")) {
                    line = line + ";";
                }
                sb.append(line);
                if (i < lines.length - 1) sb.append("\n");
            }
            out = sb.toString();
        }
        return out;
    }

    public static String generateTemplate(String lang, String task) {
        String l = lang == null ? "ps1" : lang.toLowerCase();
        String safeTask = (task == null || task.isEmpty()) ? "mission" : task;
        switch (l) {
            case "py":
            case "python":
                return "def run():\n    print('Napoleon task: " + safeTask + "')\n\nif __name__ == '__main__':\n    run()\n";
            case "sh":
            case "bash":
                return "#!/usr/bin/env bash\nset -euo pipefail\necho 'Napoleon task: " + safeTask + "'\n";
            case "js":
                return "function run() {\n  console.log('Napoleon task: " + safeTask + "');\n}\nrun();\n";
            case "html":
                return "<!doctype html>\n<html><body><h1>" + safeTask + "</h1></body></html>\n";
            case "c":
                return "#include <stdio.h>\nint main(void) {\n    printf(\"Napoleon task: " + safeTask + "\\n\");\n    return 0;\n}\n";
            default:
                return "Write-Host 'Napoleon task: " + safeTask + "' -ForegroundColor Cyan\n";
        }
    }

    public static String randomRoast() {
        return ROASTS[RNG.nextInt(ROASTS.length)];
    }

    private static String balancePair(String s, char open, char close) {
        int diff = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == open) diff++;
            else if (c == close) diff--;
        }
        if (diff > 0) {
            StringBuilder sb = new StringBuilder(s);
            for (int i = 0; i < diff; i++) sb.append(close);
            return sb.toString();
        }
        return s;
    }
}

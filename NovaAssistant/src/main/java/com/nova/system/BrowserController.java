package com.nova.system;

import com.nova.logging.NovaLogger;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Browser Controller Module
 * Opens websites and performs web searches
 */
public class BrowserController {

    /**
     * Open a URL in the default browser
     */
    public String openWebsite(String url) {
        try {
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
                NovaLogger.log("WEB", "Opened URL: " + url);
                return "🌐 Opening " + extractDomain(url) + " in your browser...";
            } else {
                // Fallback for systems where Desktop API doesn't work
                Runtime.getRuntime().exec(new String[]{"cmd.exe", "/c", "start", url});
                return "🌐 Opening " + url + " in your browser...";
            }
        } catch (Exception e) {
            // Final fallback
            try {
                Runtime.getRuntime().exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", url});
                return "🌐 Opening " + url + "...";
            } catch (IOException ex) {
                NovaLogger.log("ERROR", "Could not open URL: " + e.getMessage());
                return "❌ Could not open browser: " + e.getMessage() + "\nURL: " + url;
            }
        }
    }

    /**
     * Search Google for a query
     */
    public String searchGoogle(String query) {
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String url = "https://www.google.com/search?q=" + encoded;
        NovaLogger.log("WEB", "Searching Google: " + query);
        return openWebsite(url);
    }

    /**
     * Search YouTube for a query
     */
    public String searchYouTube(String query) {
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String url = "https://www.youtube.com/results?search_query=" + encoded;
        NovaLogger.log("WEB", "Searching YouTube: " + query);
        return openWebsite(url);
    }

    /**
     * Search Wikipedia
     */
    public String searchWikipedia(String query) {
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String url = "https://en.wikipedia.org/wiki/Special:Search?search=" + encoded;
        return openWebsite(url);
    }

    private String extractDomain(String url) {
        try {
            String domain = url.replace("https://", "").replace("http://", "").replace("www.", "");
            int slash = domain.indexOf('/');
            return slash > 0 ? domain.substring(0, slash) : domain;
        } catch (Exception e) {
            return url;
        }
    }
}

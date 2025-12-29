package org.openjfx;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Pfctl {
    public static String GetStatus() {
        var script = Osascript.Cmd("pfctl -s info").
            WithAlert("pfctl: get status: OK");
        script.Exec();
        Pattern pattern = Pattern.compile("(Status: [a-zA-Z]+)");
        for (String line : script.GetResponseLines()) {
            Matcher matcher = pattern.matcher(line);
            if (matcher.find()) {
                return matcher.group();
            }
        }
        return "pfctl: status tag not found.";
    }

    public static String Start() {
        var script = Osascript.Cmd("cat /etc/pf.conf /opt/sample_ips.conf | pfctl -Ef -").
            WithAlert("pfctl: Start: OK");
        return script.Exec();
    }

    public static String Stop() {
        var script = Osascript.Cmd("pfctl -d").
            WithAlert("pfctl: Stop: OK");
        return script.Exec();
    }

    public static String LoadSampleConf() {
        var script = Osascript.Cmd("cat /etc/pf.conf /opt/sample_ips.conf | pfctl -f -").
            WithAlert("pfctl: load sample conf: OK");
        return script.Exec();
    }

    public static void SaveSampleConf() {
        var conf = new File("/opt/sample_ips.conf");
        var sb = new StringBuilder();
        for (String table : Pfctl.GetAllTables()) {
            sb.append("anchor \"");
            sb.append(table);
            sb.append("\"\n");

            sb.append("table <");
            sb.append(table);
            sb.append("> persist {");
            sb.append(
                String.join(", ", Pfctl.ShowTable(table))
            );
            sb.append("}\n");

            sb.append("block from <");
            sb.append(table);
            sb.append("> to any\n");
        }

        try {
            var writer = new FileWriter(conf, false);
            writer.append(sb.toString());
            writer.close();
        } catch (IOException e) {
            // "Error: could not write /opt/sample_ips.conf";
        }
    }

    public static String AddAnchor(String name) {
        var conf = new File("/opt/sample_ips.conf");
        try {
            var writer = new FileWriter(conf, true);
            writer.append("anchor \"" + name + "\"\n");
            writer.close();
        } catch (IOException e) {
            return "Error: could not write/opt/sample_ips.conf";
        }
        return "AddAnchor: OK";
    }

    public static String EraseAnchor(String name) {
        var script = Osascript.Cmd("echo '' | pfctl -a " + name + " -f -").
            WithAlert("pfctl: erase anchor rule: OK");
        return script.Exec();
    }

    public static String BlockTable(String name) {
        var anchorRule = "table <" + name + "> persist\nblock from <" + name + "> to any";
        var script = Osascript.Cmd("echo '" + anchorRule + "' | pfctl -a " + name + " -f -").
            WithAlert("pfctl: alter table rule: OK");
        return script.Exec();
    }

    public static Collection<String> GetAllTables() {
        var script = Osascript.Cmd("pfctl -s Tables");
        script.Exec();
        ArrayList<String> result = new ArrayList<String>();
        for (String line : script.GetResponseLines()) {
            if (!line.trim().isBlank()) {
                result.add(line.trim());
            }
        }
        return result;
    }

    public static String InitTable(String name) {
        var script = Osascript.Cmd("echo '' | pfctl -t " + name + " -T replace -f -").
            WithAlert("pfctl: init table: OK");
        return script.Exec();
    }

    public static String DeleteTable(String name) {
        var script = Osascript.Cmd("pfctl -t " + name + " -T kill").
            WithAlert("pfctl: delete table: OK");
        return script.Exec();
    }

    public static Collection<String> ShowTable(String name) {
        var script = Osascript.Cmd("pfctl -t " + name + " -T show");
        script.Exec();
        ArrayList<String> result = new ArrayList<String>();
        for (String line : script.GetResponseLines()) {
            if (!line.trim().isBlank()) {
                result.add(line.trim());
            }
        }
        return result;
    }

    public static String AddIPToTable(String name, String ip) {
        var script = Osascript.Cmd("pfctl -t " + name + " -T add " + ip).
            WithAlert("pfctl: add IP to table: OK");
        return script.Exec();
    }

    public static String DeleteIPFromTable(String name, String ip) {
        var script = Osascript.Cmd("pfctl -t " + name + " -T delete " + ip).
            WithAlert("pfctl: add IP to table: OK");
        return script.Exec();
    }

    public static void ShowLog() {
        Osascript.Cmd("open -a TextEdit debug.log").Exec();
    }
}

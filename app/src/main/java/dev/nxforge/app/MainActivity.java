package dev.nxforge.app;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.nxforge.mtk.GpuProfile;
import dev.nxforge.mtk.MtkGpuDetector;
import dev.nxforge.mtk.MtkVulkanReadiness;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private TextView resultView;
    private TextView deviceView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(24), dp(20), dp(24));

        TextView title = new TextView(this);
        title.setText("NXForge MTK Diagnostics");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        content.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("MediaTek identification and Switch Vulkan backend readiness check");
        subtitle.setTextSize(14);
        subtitle.setPadding(0, dp(8), 0, dp(18));
        content.addView(subtitle, matchWrap());

        deviceView = new TextView(this);
        deviceView.setTextSize(14);
        deviceView.setText(deviceSummary("Not probed yet"));
        content.addView(deviceView, matchWrap());

        Button probeButton = new Button(this);
        probeButton.setText("Probe Vulkan");
        probeButton.setOnClickListener(view -> runVulkanProbe());
        LinearLayout.LayoutParams buttonParams = matchWrap();
        buttonParams.topMargin = dp(18);
        content.addView(probeButton, buttonParams);

        TextView heading = new TextView(this);
        heading.setText("Vulkan and compatibility report");
        heading.setTextSize(18);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setPadding(0, dp(22), 0, dp(8));
        content.addView(heading, matchWrap());

        resultView = new TextView(this);
        resultView.setTextSize(13);
        resultView.setTypeface(Typeface.MONOSPACE);
        resultView.setTextIsSelectable(true);
        resultView.setPadding(dp(12), dp(12), dp(12), dp(12));
        resultView.setBackgroundColor(0xFFF1F3F5);
        resultView.setText("Tap “Probe Vulkan” to query the Vulkan loader, GPU features and Peanuts Native backend requirements.");
        content.addView(resultView, matchWrap());

        TextView disclaimer = new TextView(this);
        disclaimer.setText("A readiness result checks reported hardware capabilities only. It does not install or replace a GPU driver, render a Switch game, or guarantee per-game compatibility.");
        disclaimer.setTextSize(12);
        disclaimer.setPadding(0, dp(18), 0, 0);
        content.addView(disclaimer, matchWrap());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        setContentView(scroll);
    }

    private void runVulkanProbe() {
        resultView.setText("Querying Vulkan...");
        try {
            String raw = NativeVulkanProbe.runProbe();
            JSONObject report = new JSONObject(raw);
            JSONArray devices = report.optJSONArray("devices");
            String gpuName = "";
            if (devices != null && devices.length() > 0) {
                gpuName = devices.getJSONObject(0).optString("name", "");
            }
            GpuProfile profile = MtkGpuDetector.classify(
                    Build.MANUFACTURER, Build.HARDWARE, gpuName, gpuName);
            deviceView.setText(deviceSummary(profile.name() + (gpuName.isEmpty() ? "" : "\nDetected GPU: " + gpuName)));

            StringBuilder output = new StringBuilder(report.toString(2));
            if (devices != null && devices.length() > 0) {
                JSONObject device = devices.getJSONObject(0);
                output.append("\n\n").append(readinessText(device));
            } else {
                output.append("\n\nNo Vulkan physical device was reported by the system loader.");
            }
            resultView.setText(output.toString());
        } catch (LinkageError error) {
            resultView.setText("Native Vulkan probe could not be loaded: " + error.getClass().getSimpleName()
                    + ": " + String.valueOf(error.getMessage()));
        } catch (Exception error) {
            resultView.setText("Vulkan probe failed: " + error.getClass().getSimpleName()
                    + ": " + String.valueOf(error.getMessage()));
        }
    }

    private String readinessText(JSONObject device) {
        JSONArray extensionArray = device.optJSONArray("extensions");
        List<String> extensions = new ArrayList<>();
        if (extensionArray != null) {
            for (int i = 0; i < extensionArray.length(); i++) {
                String value = extensionArray.optString(i, "");
                if (!value.isEmpty()) extensions.add(value);
            }
        }
        JSONObject features = device.optJSONObject("features");
        if (features == null) features = new JSONObject();
        Boolean mapMemoryPlaced = device.isNull("memoryMapPlaced")
                ? null : device.optBoolean("memoryMapPlaced");
        MtkVulkanReadiness.Snapshot snapshot = new MtkVulkanReadiness.Snapshot(
                device.optString("apiVersion", ""),
                extensions,
                true,
                device.optBoolean("combinedGraphicsComputeQueue"),
                device.optBoolean("featuresQueried"),
                features.optBoolean("timelineSemaphore"),
                features.optBoolean("dynamicRendering"),
                features.optBoolean("descriptorBindingSampledImageUpdateAfterBind"),
                features.optBoolean("descriptorBindingPartiallyBound"),
                features.optBoolean("runtimeDescriptorArray"),
                mapMemoryPlaced,
                features.optBoolean("textureCompressionBC"));
        return MtkVulkanReadiness.evaluate(snapshot).toDisplayText();
    }

    private String deviceSummary(String gpuProfile) {
        return String.format(Locale.ROOT,
                "Manufacturer: %s\nModel: %s\nHardware: %s\nAndroid API: %d\nSupported ABIs: %s\nGPU classification: %s",
                Build.MANUFACTURER,
                Build.MODEL,
                Build.HARDWARE,
                Build.VERSION.SDK_INT,
                join(Build.SUPPORTED_ABIS),
                gpuProfile);
    }

    private String join(String[] values) {
        StringBuilder result = new StringBuilder();
        for (String value : values) {
            if (result.length() > 0) result.append(", ");
            result.append(value);
        }
        return result.toString();
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

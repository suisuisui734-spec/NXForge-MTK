#include <jni.h>
#include <vulkan/vulkan.h>

#include <cstdint>
#include <sstream>
#include <string>
#include <vector>

namespace {

std::string jsonEscape(const char* input) {
    std::string output;
    if (input == nullptr) return output;
    for (const unsigned char ch : std::string(input)) {
        switch (ch) {
            case '"': output += "\\\""; break;
            case '\\': output += "\\\\"; break;
            case '\n': output += "\\n"; break;
            case '\r': output += "\\r"; break;
            case '\t': output += "\\t"; break;
            default:
                if (ch < 0x20) {
                    const char hex[] = "0123456789abcdef";
                    output += "\\u00";
                    output += hex[(ch >> 4) & 0x0f];
                    output += hex[ch & 0x0f];
                } else {
                    output += static_cast<char>(ch);
                }
        }
    }
    return output;
}

std::string versionString(uint32_t version) {
    std::ostringstream out;
    out << VK_VERSION_MAJOR(version) << "."
        << VK_VERSION_MINOR(version) << "."
        << VK_VERSION_PATCH(version);
    return out.str();
}

const char* deviceTypeName(VkPhysicalDeviceType type) {
    switch (type) {
        case VK_PHYSICAL_DEVICE_TYPE_INTEGRATED_GPU: return "integrated_gpu";
        case VK_PHYSICAL_DEVICE_TYPE_DISCRETE_GPU: return "discrete_gpu";
        case VK_PHYSICAL_DEVICE_TYPE_VIRTUAL_GPU: return "virtual_gpu";
        case VK_PHYSICAL_DEVICE_TYPE_CPU: return "cpu";
        default: return "other";
    }
}

bool hasExtension(const std::vector<VkExtensionProperties>& extensions, const char* name) {
    for (const auto& extension : extensions) {
        if (std::string(extension.extensionName) == name) return true;
    }
    return false;
}

std::string resultJson(const char* stage, VkResult result) {
    std::ostringstream out;
    out << "{\"available\":false,\"stage\":\"" << stage
        << "\",\"vkResult\":" << static_cast<int>(result)
        << ",\"devices\":[]}";
    return out.str();
}

}  // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_dev_nxforge_app_NativeVulkanProbe_runProbe(JNIEnv* env, jclass) {
    VkApplicationInfo applicationInfo{};
    applicationInfo.sType = VK_STRUCTURE_TYPE_APPLICATION_INFO;
    applicationInfo.pApplicationName = "NXForge MTK Diagnostics";
    applicationInfo.applicationVersion = 1;
    applicationInfo.pEngineName = "NXForge";
    applicationInfo.engineVersion = 1;
    applicationInfo.apiVersion = VK_API_VERSION_1_0;

    VkInstanceCreateInfo createInfo{};
    createInfo.sType = VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO;
    createInfo.pApplicationInfo = &applicationInfo;

    VkInstance instance = VK_NULL_HANDLE;
    const VkResult createResult = vkCreateInstance(&createInfo, nullptr, &instance);
    if (createResult != VK_SUCCESS) {
        const std::string json = resultJson("vkCreateInstance", createResult);
        return env->NewStringUTF(json.c_str());
    }

    uint32_t deviceCount = 0;
    VkResult enumerateResult = vkEnumeratePhysicalDevices(instance, &deviceCount, nullptr);
    if (enumerateResult != VK_SUCCESS) {
        vkDestroyInstance(instance, nullptr);
        const std::string json = resultJson("vkEnumeratePhysicalDevices", enumerateResult);
        return env->NewStringUTF(json.c_str());
    }

    std::vector<VkPhysicalDevice> physicalDevices(deviceCount);
    if (deviceCount > 0) {
        enumerateResult = vkEnumeratePhysicalDevices(instance, &deviceCount, physicalDevices.data());
        if (enumerateResult != VK_SUCCESS) {
            vkDestroyInstance(instance, nullptr);
            const std::string json = resultJson("vkEnumeratePhysicalDevices", enumerateResult);
            return env->NewStringUTF(json.c_str());
        }
    }

    std::ostringstream out;
    out << "{\"available\":" << (deviceCount > 0 ? "true" : "false")
        << ",\"instanceCreated\":true"
        << ",\"physicalDeviceCount\":" << deviceCount
        << ",\"devices\":[";

    for (uint32_t index = 0; index < deviceCount; ++index) {
        if (index > 0) out << ",";
        VkPhysicalDeviceProperties properties{};
        vkGetPhysicalDeviceProperties(physicalDevices[index], &properties);

        uint32_t queueCount = 0;
        vkGetPhysicalDeviceQueueFamilyProperties(physicalDevices[index], &queueCount, nullptr);
        std::vector<VkQueueFamilyProperties> queues(queueCount);
        if (queueCount > 0) {
            vkGetPhysicalDeviceQueueFamilyProperties(physicalDevices[index], &queueCount, queues.data());
        }

        bool graphicsQueue = false;
        bool computeQueue = false;
        for (const auto& queue : queues) {
            if (queue.queueCount == 0) continue;
            graphicsQueue = graphicsQueue || ((queue.queueFlags & VK_QUEUE_GRAPHICS_BIT) != 0);
            computeQueue = computeQueue || ((queue.queueFlags & VK_QUEUE_COMPUTE_BIT) != 0);
        }

        uint32_t extensionCount = 0;
        VkResult extensionResult = vkEnumerateDeviceExtensionProperties(
                physicalDevices[index], nullptr, &extensionCount, nullptr);
        std::vector<VkExtensionProperties> extensions;
        if (extensionResult == VK_SUCCESS && extensionCount > 0) {
            extensions.resize(extensionCount);
            extensionResult = vkEnumerateDeviceExtensionProperties(
                    physicalDevices[index], nullptr, &extensionCount, extensions.data());
            if (extensionResult != VK_SUCCESS) extensions.clear();
        }

        VkPhysicalDeviceMemoryProperties memory{};
        vkGetPhysicalDeviceMemoryProperties(physicalDevices[index], &memory);
        uint64_t localMemoryBytes = 0;
        for (uint32_t heap = 0; heap < memory.memoryHeapCount; ++heap) {
            if ((memory.memoryHeaps[heap].flags & VK_MEMORY_HEAP_DEVICE_LOCAL_BIT) != 0) {
                localMemoryBytes += memory.memoryHeaps[heap].size;
            }
        }

        out << "{"
            << "\"name\":\"" << jsonEscape(properties.deviceName) << "\","
            << "\"type\":\"" << deviceTypeName(properties.deviceType) << "\","
            << "\"vendorId\":" << properties.vendorID << ","
            << "\"deviceId\":" << properties.deviceID << ","
            << "\"apiVersion\":\"" << versionString(properties.apiVersion) << "\","
            << "\"driverVersionRaw\":" << properties.driverVersion << ","
            << "\"queueFamilyCount\":" << queueCount << ","
            << "\"graphicsQueue\":" << (graphicsQueue ? "true" : "false") << ","
            << "\"computeQueue\":" << (computeQueue ? "true" : "false") << ","
            << "\"deviceExtensionCount\":" << extensions.size() << ","
            << "\"hasSwapchainExtension\":"
            << (hasExtension(extensions, VK_KHR_SWAPCHAIN_EXTENSION_NAME) ? "true" : "false") << ","
            << "\"deviceLocalHeapBytes\":" << localMemoryBytes
            << "}";
    }

    out << "],\"note\":\"Enumeration only; no logical device or rendering workload was created.\"}";
    vkDestroyInstance(instance, nullptr);

    const std::string json = out.str();
    return env->NewStringUTF(json.c_str());
}

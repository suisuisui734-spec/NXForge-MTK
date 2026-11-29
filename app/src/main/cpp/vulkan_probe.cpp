#include <jni.h>
#include <vulkan/vulkan.h>

#include <algorithm>
#include <cstdint>
#include <sstream>
#include <string>
#include <vector>

namespace {

// Android NDK 27's Vulkan headers predate VK_EXT_map_memory_placed.
// This local layout is used only for vkGetPhysicalDeviceFeatures2 queries.
struct NxPhysicalDeviceMapMemoryPlacedFeaturesEXT {
    VkStructureType sType;
    void* pNext;
    VkBool32 memoryMapPlaced;
    VkBool32 memoryMapRangePlaced;
    VkBool32 memoryUnmapReserve;
};

constexpr VkStructureType kMapMemoryPlacedFeaturesSType =
        static_cast<VkStructureType>(1000272000);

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
    uint32_t loaderApiVersion = VK_API_VERSION_1_0;
    auto enumerateInstanceVersion = reinterpret_cast<PFN_vkEnumerateInstanceVersion>(
            vkGetInstanceProcAddr(VK_NULL_HANDLE, "vkEnumerateInstanceVersion"));
    if (enumerateInstanceVersion != nullptr &&
            enumerateInstanceVersion(&loaderApiVersion) != VK_SUCCESS) {
        loaderApiVersion = VK_API_VERSION_1_0;
    }

    VkApplicationInfo applicationInfo{};
    applicationInfo.sType = VK_STRUCTURE_TYPE_APPLICATION_INFO;
    applicationInfo.pApplicationName = "NXForge MTK Diagnostics";
    applicationInfo.applicationVersion = 1;
    applicationInfo.pEngineName = "NXForge";
    applicationInfo.engineVersion = 1;
    applicationInfo.apiVersion = std::min(loaderApiVersion, VK_API_VERSION_1_3);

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

    auto getFeatures2 = reinterpret_cast<PFN_vkGetPhysicalDeviceFeatures2>(
            vkGetInstanceProcAddr(instance, "vkGetPhysicalDeviceFeatures2"));
    if (getFeatures2 == nullptr) {
        getFeatures2 = reinterpret_cast<PFN_vkGetPhysicalDeviceFeatures2>(
                vkGetInstanceProcAddr(instance, "vkGetPhysicalDeviceFeatures2KHR"));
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
        bool combinedGraphicsComputeQueue = false;
        for (const auto& queue : queues) {
            if (queue.queueCount == 0) continue;
            graphicsQueue = graphicsQueue || ((queue.queueFlags & VK_QUEUE_GRAPHICS_BIT) != 0);
            computeQueue = computeQueue || ((queue.queueFlags & VK_QUEUE_COMPUTE_BIT) != 0);
            combinedGraphicsComputeQueue = combinedGraphicsComputeQueue ||
                    ((queue.queueFlags & (VK_QUEUE_GRAPHICS_BIT | VK_QUEUE_COMPUTE_BIT)) ==
                     (VK_QUEUE_GRAPHICS_BIT | VK_QUEUE_COMPUTE_BIT));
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

        const bool hasMapMemoryPlaced = hasExtension(extensions, "VK_EXT_map_memory_placed");
        const bool hasMapMemory2 = hasExtension(extensions, "VK_KHR_map_memory2");

        bool featuresQueried = false;
        bool timelineSemaphore = false;
        bool dynamicRendering = false;
        bool descriptorBindingSampledImageUpdateAfterBind = false;
        bool descriptorBindingPartiallyBound = false;
        bool runtimeDescriptorArray = false;
        bool textureCompressionBC = false;
        bool memoryMapPlacedQueried = false;
        bool memoryMapPlaced = false;

        if (properties.apiVersion >= VK_API_VERSION_1_3 && getFeatures2 != nullptr) {
            VkPhysicalDeviceVulkan13Features features13{};
            features13.sType = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_3_FEATURES;
            VkPhysicalDeviceVulkan12Features features12{};
            features12.sType = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_2_FEATURES;
            features12.pNext = &features13;

            NxPhysicalDeviceMapMemoryPlacedFeaturesEXT placedFeatures{};
            placedFeatures.sType = kMapMemoryPlacedFeaturesSType;
            if (hasMapMemoryPlaced) {
                features13.pNext = &placedFeatures;
                memoryMapPlacedQueried = true;
            }

            VkPhysicalDeviceFeatures2 features2{};
            features2.sType = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_FEATURES_2;
            features2.pNext = &features12;
            getFeatures2(physicalDevices[index], &features2);

            featuresQueried = true;
            timelineSemaphore = features12.timelineSemaphore == VK_TRUE;
            descriptorBindingSampledImageUpdateAfterBind =
                    features12.descriptorBindingSampledImageUpdateAfterBind == VK_TRUE;
            descriptorBindingPartiallyBound =
                    features12.descriptorBindingPartiallyBound == VK_TRUE;
            runtimeDescriptorArray = features12.runtimeDescriptorArray == VK_TRUE;
            dynamicRendering = features13.dynamicRendering == VK_TRUE;
            textureCompressionBC = features2.features.textureCompressionBC == VK_TRUE;
            memoryMapPlaced = placedFeatures.memoryMapPlaced == VK_TRUE;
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
            << "\"combinedGraphicsComputeQueue\":" << (combinedGraphicsComputeQueue ? "true" : "false") << ","
            << "\"deviceExtensionCount\":" << extensions.size() << ","
            << "\"extensions\":[";
        for (size_t extensionIndex = 0; extensionIndex < extensions.size(); ++extensionIndex) {
            if (extensionIndex > 0) out << ",";
            out << "\"" << jsonEscape(extensions[extensionIndex].extensionName) << "\"";
        }
        out << "],"
            << "\"requiredExtensions\":{"
            << "\"swapchain\":" << (hasExtension(extensions, VK_KHR_SWAPCHAIN_EXTENSION_NAME) ? "true" : "false") << ","
            << "\"mapMemory2\":" << (hasMapMemory2 ? "true" : "false") << ","
            << "\"mapMemoryPlaced\":" << (hasMapMemoryPlaced ? "true" : "false")
            << "},"
            << "\"featuresQueried\":" << (featuresQueried ? "true" : "false") << ","
            << "\"features\":{"
            << "\"timelineSemaphore\":" << (timelineSemaphore ? "true" : "false") << ","
            << "\"dynamicRendering\":" << (dynamicRendering ? "true" : "false") << ","
            << "\"descriptorBindingSampledImageUpdateAfterBind\":" << (descriptorBindingSampledImageUpdateAfterBind ? "true" : "false") << ","
            << "\"descriptorBindingPartiallyBound\":" << (descriptorBindingPartiallyBound ? "true" : "false") << ","
            << "\"runtimeDescriptorArray\":" << (runtimeDescriptorArray ? "true" : "false") << ","
            << "\"textureCompressionBC\":" << (textureCompressionBC ? "true" : "false")
            << "},"
            << "\"memoryMapPlacedQueried\":" << (memoryMapPlacedQueried ? "true" : "false") << ","
            << "\"memoryMapPlaced\":";
        if (memoryMapPlacedQueried) out << (memoryMapPlaced ? "true" : "false");
        else out << "null";
        out << ","
            << "\"deviceLocalHeapBytes\":" << localMemoryBytes
            << "}";
    }

    out << "],\"note\":\"Capability enumeration only; no logical device or game rendering workload was created.\"}";
    vkDestroyInstance(instance, nullptr);

    const std::string json = out.str();
    return env->NewStringUTF(json.c_str());
}

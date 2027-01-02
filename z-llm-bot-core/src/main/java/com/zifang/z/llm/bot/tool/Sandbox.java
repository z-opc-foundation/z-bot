package com.zifang.z.llm.bot.tool;

import java.io.File;
import java.io.IOException;

/**
 * 文件沙箱：所有文件类工具的路径都相对本 profile 的沙箱根解析（缺省 {@code <profile>/workspace}），
 * 越界（{@code ..} 逃逸到根目录之外）直接拒绝。
 */
public final class Sandbox {

    private final File root;

    /**
     * @param rootPath 沙箱根；给空则回落到 profile 的 {@code workspace} 目录
     *                 （{@code -Dz.llm.bot.sandbox} &gt; {@code <configDir>/workspace}，见
     *                 {@link com.zifang.z.llm.bot.config.BotConfig#resolveWorkspaceDir}）。
     */
    public Sandbox(String rootPath) {
        this.root = new File(rootPath == null || rootPath.trim().isEmpty()
                ? com.zifang.z.llm.bot.config.BotConfig.resolveWorkspaceDir(null, null).getPath()
                : rootPath.trim());
        if (!root.exists()) {
            this.root.mkdirs();
        }
    }

    public File root() {
        return root;
    }

    /**
     * 把工具入参解析成沙箱内的绝对路径。
     *
     * @return 规范化后的文件
     * @throws IOException 路径逃逸出沙箱
     */
    public File resolve(String path) throws IOException {
        File target = new File(root, path == null ? "" : path);
        String canonical = target.getCanonicalPath();
        if (!canonical.startsWith(root.getCanonicalPath() + File.separator)
                && !canonical.equals(root.getCanonicalPath())) {
            throw new IOException("路径超出沙箱目录: 「" + canonical + "」不在「" + root + "」下");
        }
        return new File(canonical);
    }
}

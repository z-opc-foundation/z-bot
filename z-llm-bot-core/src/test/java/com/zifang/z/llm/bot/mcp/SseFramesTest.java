package com.zifang.z.llm.bot.mcp;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * {@code StreamableHttpMcpTransport.sseFrames} 的行为契约（切帧口径）。
 *
 * <p>先钉住现状再换实现：这层是 JSON-RPC over SSE 的入口，切错帧 = 响应错配。
 */
public class SseFramesTest {

    @Test
    public void singleFrame() {
        assertEquals(Arrays.asList("{\"id\":1}"),
                StreamableHttpMcpTransport.sseFrames("data: {\"id\":1}\n\n"));
    }

    @Test
    public void multipleFramesSeparatedByBlankLines() {
        List<String> frames = StreamableHttpMcpTransport.sseFrames(
                "data: {\"id\":1}\n\ndata: {\"id\":2}\n\n");
        assertEquals(Arrays.asList("{\"id\":1}", "{\"id\":2}"), frames);
    }

    @Test
    public void multiLineDataJoinedWithNewline() {
        List<String> frames = StreamableHttpMcpTransport.sseFrames("data: line1\ndata: line2\n\n");
        assertEquals(Arrays.asList("line1\nline2"), frames);
    }

    @Test
    public void commentLinesAreSkipped() {
        List<String> frames = StreamableHttpMcpTransport.sseFrames(
                ": keep-alive\n\n: another\ndata: {\"id\":3}\n\n");
        assertEquals(Arrays.asList("{\"id\":3}"), frames);
    }

    @Test
    public void dataWithoutSpaceAfterColonIsAccepted() {
        assertEquals(Arrays.asList("{\"id\":4}"),
                StreamableHttpMcpTransport.sseFrames("data:{\"id\":4}\n\n"));
    }

    @Test
    public void residualFrameWithoutTrailingBlankLineIsEmitted() {
        assertEquals(Arrays.asList("{\"id\":5}"),
                StreamableHttpMcpTransport.sseFrames("data: {\"id\":5}"));
    }

    @Test
    public void crlfIsHandled() {
        assertEquals(Arrays.asList("{\"id\":6}"),
                StreamableHttpMcpTransport.sseFrames("data: {\"id\":6}\r\n\r\n"));
    }

    @Test
    public void emptyAndNullInputYieldNoFrames() {
        assertTrue(StreamableHttpMcpTransport.sseFrames(null).isEmpty());
        assertTrue(StreamableHttpMcpTransport.sseFrames("").isEmpty());
        assertTrue("只有注释与空行不算帧", StreamableHttpMcpTransport.sseFrames(": ping\n\n").isEmpty());
    }

    @Test
    public void eventAndIdLinesDoNotBreakFrames() {
        List<String> frames = StreamableHttpMcpTransport.sseFrames(
                "event: message\nid: 42\ndata: {\"id\":7}\n\n");
        assertEquals(Arrays.asList("{\"id\":7}"), frames);
    }
}

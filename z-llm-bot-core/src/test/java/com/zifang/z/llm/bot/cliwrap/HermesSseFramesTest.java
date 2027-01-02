package com.zifang.z.llm.bot.cliwrap;

import com.zifang.util.http.sse.SseParser;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * {@code HermesProcessWrapper.completedFrames} 的切帧契约（逐行喂入的增量语义）。
 */
public class HermesSseFramesTest {

    private static List<String> feed(SseParser parser, String... lines) {
        List<String> out = new ArrayList<>();
        for (String line : lines) {
            out.addAll(HermesProcessWrapper.completedFrames(parser, line));
        }
        return out;
    }

    @Test
    public void frameCompletesOnBlankLine() {
        SseParser parser = new SseParser();
        assertTrue(HermesProcessWrapper.completedFrames(parser, "data: {\"id\":1}").isEmpty());
        assertEquals(Collections.singletonList("{\"id\":1}"),
                HermesProcessWrapper.completedFrames(parser, ""));
    }

    @Test
    public void multiLineDataJoinedWithNewline() {
        assertEquals(Collections.singletonList("line1\nline2"),
                feed(new SseParser(), "data: line1", "data: line2", ""));
    }

    @Test
    public void commentLinesIgnored() {
        assertEquals(Collections.singletonList("x"),
                feed(new SseParser(), ": keep-alive", "data: x", ""));
    }

    @Test
    public void dataWithoutSpaceAfterColonIsAccepted() {
        assertEquals(Collections.singletonList("{\"id\":2}"),
                feed(new SseParser(), "data:{\"id\":2}", ""));
    }

    @Test
    public void eventAndIdLinesDoNotBreakFrames() {
        assertEquals(Collections.singletonList("y"),
                feed(new SseParser(), "event: message", "id: 7", "data: y", ""));
    }

    @Test
    public void consecutiveFramesEachEmittedOnce() {
        assertEquals(Arrays.asList("a", "b"),
                feed(new SseParser(), "data: a", "", "data: b", ""));
    }

    @Test
    public void doneFrameKeepsItsMarkerForCaller() {
        assertEquals(Collections.singletonList("[DONE]"),
                feed(new SseParser(), "data: [DONE]", ""));
    }

    @Test
    public void blankLineWithoutPendingDataYieldsNothing() {
        assertTrue(feed(new SseParser(), "", "").isEmpty());
    }
}

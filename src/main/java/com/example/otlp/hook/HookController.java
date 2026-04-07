package com.example.otlp.hook;

import com.example.otlp.hook.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hooks")
public class HookController {

    private final HookProcessor hookProcessor;

    public HookController(HookProcessor hookProcessor) {
        this.hookProcessor = hookProcessor;
    }

    @PostMapping("/PreToolUse")
    public ResponseEntity<Void> handlePreToolUse(@RequestBody PreToolUseEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/PostToolUse")
    public ResponseEntity<Void> handlePostToolUse(@RequestBody PostToolUseEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/PostToolUseFailure")
    public ResponseEntity<Void> handlePostToolUseFailure(@RequestBody PostToolUseFailureEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/UserPromptSubmit")
    public ResponseEntity<Void> handleUserPromptSubmit(@RequestBody UserPromptSubmitEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/Stop")
    public ResponseEntity<Void> handleStop(@RequestBody StopEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/SubagentStart")
    public ResponseEntity<Void> handleSubagentStart(@RequestBody SubagentStartEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/SubagentStop")
    public ResponseEntity<Void> handleSubagentStop(@RequestBody SubagentStopEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/PreCompact")
    public ResponseEntity<Void> handlePreCompact(@RequestBody PreCompactEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/PostCompact")
    public ResponseEntity<Void> handlePostCompact(@RequestBody PostCompactEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/PermissionRequest")
    public ResponseEntity<Void> handlePermissionRequest(@RequestBody PermissionRequestEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/Elicitation")
    public ResponseEntity<Void> handleElicitation(@RequestBody ElicitationEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/ElicitationResult")
    public ResponseEntity<Void> handleElicitationResult(@RequestBody ElicitationResultEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/InstructionsLoaded")
    public ResponseEntity<Void> handleInstructionsLoaded(@RequestBody InstructionsLoadedEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/PermissionDenied")
    public ResponseEntity<Void> handlePermissionDenied(@RequestBody PermissionDeniedEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/Notification")
    public ResponseEntity<Void> handleNotification(@RequestBody NotificationEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/SessionStart")
    public ResponseEntity<Void> handleSessionStart(@RequestBody SessionStartEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/SessionEnd")
    public ResponseEntity<Void> handleSessionEnd(@RequestBody SessionEndEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/StopFailure")
    public ResponseEntity<Void> handleStopFailure(@RequestBody StopFailureEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/Setup")
    public ResponseEntity<Void> handleSetup(@RequestBody SetupEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/TeammateIdle")
    public ResponseEntity<Void> handleTeammateIdle(@RequestBody TeammateIdleEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/TaskCreated")
    public ResponseEntity<Void> handleTaskCreated(@RequestBody TaskCreatedEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/TaskCompleted")
    public ResponseEntity<Void> handleTaskCompleted(@RequestBody TaskCompletedEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/ConfigChange")
    public ResponseEntity<Void> handleConfigChange(@RequestBody ConfigChangeEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/WorktreeCreate")
    public ResponseEntity<Void> handleWorktreeCreate(@RequestBody WorktreeCreateEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/WorktreeRemove")
    public ResponseEntity<Void> handleWorktreeRemove(@RequestBody WorktreeRemoveEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/CwdChanged")
    public ResponseEntity<Void> handleCwdChanged(@RequestBody CwdChangedEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/FileChanged")
    public ResponseEntity<Void> handleFileChanged(@RequestBody FileChangedEvent event) {
        hookProcessor.process(event);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{eventType}")
    public ResponseEntity<Void> handleUnknown(@PathVariable String eventType,
                                              @RequestBody(required = false) Object payload) {
        hookProcessor.processUnknown(eventType, payload);
        return ResponseEntity.noContent().build();
    }
}

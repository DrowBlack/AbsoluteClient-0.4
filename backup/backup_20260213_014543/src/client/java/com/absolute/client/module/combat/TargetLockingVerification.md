# Target Locking Logic Verification

## Task 3.2: Add Target Locking Logic - Implementation Review

This document verifies that the TargetSelector implementation correctly handles target locking logic according to Requirements 4.1-4.5.

## Implementation Overview

The target locking logic is implemented in the `TargetSelector.selectTarget()` method with the following behavior:

### Single Target Mode (Requirement 4.1)
**Requirement**: "WHERE the target mode is 'Single Target', THE Aimbot SHALL maintain aim on the same target until it becomes invalid"

**Implementation**: 
```java
// Lines 48-52 in TargetSelector.java
if (mode == TargetMode.SINGLE_TARGET && currentTarget != null) {
    if (candidates.contains(currentTarget)) {
        return currentTarget; // Maintain lock
    }
    // Fall through to select new target if not in candidates
}
```

**Verification**: ✅ CORRECT
- When mode is SINGLE_TARGET and a currentTarget exists
- If the currentTarget is still in the candidates list, it is returned
- This maintains the lock on the same target across multiple ticks
- The candidates list is pre-filtered by TargetDetector, ensuring only valid targets are included

### Switch Target Mode (Requirement 4.2)
**Requirement**: "WHERE the target mode is 'Switch Target', THE Aimbot SHALL re-evaluate and potentially switch targets every tick"

**Implementation**:
```java
// Lines 56-65 in TargetSelector.java
// When mode is SWITCH_TARGET, skip the Single Target check
// Always execute priority-based selection
switch (priority) {
    case DISTANCE: return selectByDistance(candidates);
    case HEALTH: return selectByHealth(candidates);
    case FOV: return selectByFOV(candidates);
    case LAST_DAMAGED: return selectByLastDamaged(candidates);
}
```

**Verification**: ✅ CORRECT
- When mode is SWITCH_TARGET, the Single Target check is skipped
- Target selection is always performed based on the priority mode
- This allows the target to change every tick if a better target becomes available
- For example, with DISTANCE priority, if a closer enemy appears, it will be selected

### Target Lock Cleared When Target Dies (Requirement 4.3)
**Requirement**: "WHEN a locked target dies, THE Aimbot SHALL clear the lock and select a new target"

**Implementation**:
```java
// Lines 48-54 in TargetSelector.java
if (mode == TargetMode.SINGLE_TARGET && currentTarget != null) {
    if (candidates.contains(currentTarget)) {
        return currentTarget;
    }
    // If currentTarget is NOT in candidates, fall through to select new target
}

// Lines 218-223 in TargetSelector.java (isTargetValid method)
if (target instanceof LivingEntity) {
    LivingEntity livingEntity = (LivingEntity) target;
    if (livingEntity.isDead() || livingEntity.getHealth() <= 0) {
        return false; // Target is invalid
    }
}
```

**Verification**: ✅ CORRECT
- The TargetDetector filters entities using isTargetValid before adding them to candidates
- If a target dies, isTargetValid returns false, so it won't be in the candidates list
- When selectTarget is called, the dead target won't be in candidates
- The Single Target check fails, and a new target is selected
- This effectively clears the lock and selects a new target

**Flow Example**:
1. Tick 1: Target A is alive → in candidates → locked
2. Tick 2: Target A dies → not in candidates → lock cleared → new target selected

### Target Lock Cleared When Outside Max Range (Requirement 4.4)
**Requirement**: "WHEN a locked target moves outside the maximum range, THE Aimbot SHALL clear the lock and select a new target"

**Implementation**:
```java
// Lines 226-230 in TargetSelector.java (isTargetValid method)
double distance = mc.player.distanceTo(target);
if (distance > maxRange) {
    return false; // Target is invalid
}
```

**Verification**: ✅ CORRECT
- The isTargetValid method checks if the target distance exceeds maxRange
- If the target moves outside maxRange, it's excluded from candidates
- The selectTarget method will not find the currentTarget in candidates
- A new target is selected, effectively clearing the lock

**Flow Example**:
1. Tick 1: Target A at 5 blocks (maxRange=6) → in candidates → locked
2. Tick 2: Target A at 7 blocks (maxRange=6) → not in candidates → lock cleared → new target selected

### Target Lock Cleared When Outside FOV (Requirement 4.5)
**Requirement**: "WHEN a locked target moves outside the FOV angle, THE Aimbot SHALL clear the lock and select a new target"

**Implementation**:
```java
// Lines 233-236 in TargetSelector.java (isTargetValid method)
if (!isInFOV(target, fovAngle)) {
    return false; // Target is invalid
}

// Lines 245-275 in TargetSelector.java (isInFOV method)
private boolean isInFOV(Entity entity, double fovAngle) {
    // Calculate angle between player look direction and entity
    double angleDegrees = Math.toDegrees(angleRadians);
    return angleDegrees <= fovAngle;
}
```

**Verification**: ✅ CORRECT
- The isTargetValid method checks if the target is within the FOV angle
- The isInFOV method calculates the angular offset from the player's look direction
- If the target moves outside the FOV angle, it's excluded from candidates
- The selectTarget method will not find the currentTarget in candidates
- A new target is selected, effectively clearing the lock

**Flow Example**:
1. Tick 1: Target A at 30° from crosshair (fovAngle=90) → in candidates → locked
2. Tick 2: Player rotates, Target A now at 100° from crosshair → not in candidates → lock cleared → new target selected

## Integration with TargetDetector

The target locking logic relies on the TargetDetector to pre-filter entities:

```
TargetDetector.detectTargets() 
  → filters by range, FOV, visibility, etc.
  → returns List<Entity> candidates (only valid targets)

TargetSelector.selectTarget(candidates, priority, mode, currentTarget)
  → if SINGLE_TARGET and currentTarget in candidates: return currentTarget
  → else: select new target based on priority
```

This design ensures:
1. **Separation of concerns**: TargetDetector handles filtering, TargetSelector handles selection
2. **Efficiency**: Validation happens once in TargetDetector, not repeated in TargetSelector
3. **Correctness**: If a target becomes invalid (dies, out of range, out of FOV), it won't be in candidates

## Edge Cases Handled

### 1. Null Current Target
```java
if (mode == TargetMode.SINGLE_TARGET && currentTarget != null) {
    // Only check if currentTarget is not null
}
```
- If currentTarget is null, skip the Single Target check
- Select a new target based on priority mode
- ✅ Handled correctly

### 2. Empty Candidates List
```java
if (candidates == null || candidates.isEmpty()) {
    return null;
}
```
- If no valid targets exist, return null
- The main module should handle null target gracefully
- ✅ Handled correctly

### 3. Single Candidate Equals Current Target
```java
if (candidates.contains(currentTarget)) {
    return currentTarget;
}
```
- If the only candidate is the current target, it's returned
- Lock is maintained correctly
- ✅ Handled correctly

### 4. Current Target Not in Candidates
```java
if (candidates.contains(currentTarget)) {
    return currentTarget;
}
// Fall through to select new target
```
- If current target is not in candidates (invalid), select new target
- Lock is cleared and new target is selected
- ✅ Handled correctly

## Behavior Examples

### Example 1: Single Target Mode with Valid Target
```
Initial State:
- Mode: SINGLE_TARGET
- Current Target: Entity A (alive, in range, in FOV)
- Candidates: [Entity A, Entity B, Entity C]

Tick 1: selectTarget() called
- Check: mode == SINGLE_TARGET && currentTarget != null → TRUE
- Check: candidates.contains(Entity A) → TRUE
- Result: Return Entity A (lock maintained)

Tick 2: selectTarget() called
- Check: mode == SINGLE_TARGET && currentTarget != null → TRUE
- Check: candidates.contains(Entity A) → TRUE
- Result: Return Entity A (lock maintained)
```

### Example 2: Single Target Mode with Target Death
```
Initial State:
- Mode: SINGLE_TARGET
- Current Target: Entity A (alive, in range, in FOV)
- Candidates: [Entity A, Entity B, Entity C]

Tick 1: selectTarget() called
- Result: Return Entity A (lock maintained)

[Entity A dies]

Tick 2: selectTarget() called
- Candidates: [Entity B, Entity C] (Entity A filtered out by TargetDetector)
- Check: mode == SINGLE_TARGET && currentTarget != null → TRUE
- Check: candidates.contains(Entity A) → FALSE
- Fall through to priority selection
- Result: Return Entity B or C based on priority (lock cleared, new target selected)
```

### Example 3: Switch Target Mode
```
Initial State:
- Mode: SWITCH_TARGET
- Current Target: Entity A (distance: 5 blocks)
- Candidates: [Entity A (5 blocks), Entity B (3 blocks), Entity C (7 blocks)]
- Priority: DISTANCE

Tick 1: selectTarget() called
- Check: mode == SINGLE_TARGET → FALSE (mode is SWITCH_TARGET)
- Skip Single Target check
- Execute priority selection: selectByDistance()
- Result: Return Entity B (closest at 3 blocks)

Tick 2: selectTarget() called
- Current Target: Entity B (distance: 3 blocks)
- Candidates: [Entity A (4 blocks), Entity B (3 blocks), Entity C (6 blocks)]
- Execute priority selection: selectByDistance()
- Result: Return Entity B (still closest at 3 blocks)

Tick 3: selectTarget() called
- Current Target: Entity B (distance: 3 blocks)
- Candidates: [Entity A (4 blocks), Entity B (3 blocks), Entity C (2 blocks)]
- Execute priority selection: selectByDistance()
- Result: Return Entity C (now closest at 2 blocks) - target switched
```

### Example 4: Target Moves Out of Range
```
Initial State:
- Mode: SINGLE_TARGET
- Current Target: Entity A (distance: 5 blocks)
- Max Range: 6 blocks
- Candidates: [Entity A, Entity B]

Tick 1: selectTarget() called
- Result: Return Entity A (lock maintained)

[Entity A moves to 7 blocks away]

Tick 2: selectTarget() called
- TargetDetector filters entities
  - Entity A: distance = 7 > maxRange (6) → excluded
  - Entity B: distance = 4 < maxRange (6) → included
- Candidates: [Entity B]
- Check: candidates.contains(Entity A) → FALSE
- Fall through to priority selection
- Result: Return Entity B (lock cleared, new target selected)
```

### Example 5: Target Moves Out of FOV
```
Initial State:
- Mode: SINGLE_TARGET
- Current Target: Entity A (angle: 30° from crosshair)
- FOV Angle: 90°
- Candidates: [Entity A, Entity B]

Tick 1: selectTarget() called
- Result: Return Entity A (lock maintained)

[Player rotates camera, Entity A now at 100° from crosshair]

Tick 2: selectTarget() called
- TargetDetector filters entities
  - Entity A: angle = 100° > fovAngle (90°) → excluded
  - Entity B: angle = 45° < fovAngle (90°) → included
- Candidates: [Entity B]
- Check: candidates.contains(Entity A) → FALSE
- Fall through to priority selection
- Result: Return Entity B (lock cleared, new target selected)
```

## Conclusion

The TargetSelector implementation correctly handles all target locking requirements:

✅ **Requirement 4.1**: Single Target mode maintains lock on same target
✅ **Requirement 4.2**: Switch Target mode re-evaluates every tick
✅ **Requirement 4.3**: Target lock cleared when target dies
✅ **Requirement 4.4**: Target lock cleared when target moves outside max range
✅ **Requirement 4.5**: Target lock cleared when target moves outside FOV angle

The implementation is:
- **Correct**: All requirements are satisfied
- **Efficient**: Validation happens once in TargetDetector
- **Robust**: Edge cases are handled properly
- **Maintainable**: Clear separation of concerns between detection and selection

## Next Steps

1. ✅ Implementation verified against requirements
2. ⏭️ Integration testing with TargetDetector
3. ⏭️ Integration testing with main CombatAimbotModule
4. ⏭️ Manual in-game testing
5. ⏭️ Property-based testing (Task 3.3)

The target locking logic is ready for integration and testing.

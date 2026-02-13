# TargetSelector Test Plan

## Test Coverage for Task 3.2: Target Locking Logic

This document outlines the test cases for verifying the target locking logic implementation in TargetSelector.

### Requirements Coverage
- **Requirement 4.1**: Single Target mode maintains lock on same target
- **Requirement 4.2**: Switch Target mode re-evaluates every tick
- **Requirement 4.3**: Target lock cleared when target dies
- **Requirement 4.4**: Target lock cleared when target moves outside max range
- **Requirement 4.5**: Target lock cleared when target moves outside FOV angle

## Unit Tests

### Test Suite 1: Single Target Mode Persistence

#### Test 1.1: Single Target Mode Maintains Lock
**Given**: A valid current target and multiple candidates including the current target
**When**: selectTarget is called with SINGLE_TARGET mode
**Then**: The same current target should be returned

**Validates**: Requirement 4.1

#### Test 1.2: Single Target Mode Switches When Current Invalid
**Given**: A current target that is NOT in the candidates list
**When**: selectTarget is called with SINGLE_TARGET mode
**Then**: A new target should be selected based on priority mode

**Validates**: Requirement 4.1, 4.3, 4.4, 4.5

#### Test 1.3: Single Target Mode With Null Current Target
**Given**: No current target (null) and multiple candidates
**When**: selectTarget is called with SINGLE_TARGET mode
**Then**: A new target should be selected based on priority mode

**Validates**: Requirement 4.1

### Test Suite 2: Switch Target Mode Re-evaluation

#### Test 2.1: Switch Target Mode Always Re-evaluates
**Given**: A valid current target and multiple candidates
**When**: selectTarget is called with SWITCH_TARGET mode
**Then**: The target should be selected based on priority mode, potentially different from current target

**Validates**: Requirement 4.2

#### Test 2.2: Switch Target Mode Selects Best Priority
**Given**: Multiple candidates with different priorities (e.g., different distances)
**When**: selectTarget is called with SWITCH_TARGET mode and DISTANCE priority
**Then**: The closest target should be selected, regardless of current target

**Validates**: Requirement 4.2

### Test Suite 3: Target Validation

#### Test 3.1: Validate Living Target
**Given**: A living entity within range and FOV
**When**: isTargetValid is called
**Then**: Should return true

**Validates**: Requirements 4.3, 4.4, 4.5

#### Test 3.2: Invalidate Dead Target
**Given**: A dead entity (health <= 0 or isDead() returns true)
**When**: isTargetValid is called
**Then**: Should return false

**Validates**: Requirement 4.3

#### Test 3.3: Invalidate Removed Target
**Given**: An entity that is removed from the world
**When**: isTargetValid is called
**Then**: Should return false

**Validates**: Requirement 4.3

#### Test 3.4: Invalidate Out of Range Target
**Given**: An entity beyond maxRange
**When**: isTargetValid is called
**Then**: Should return false

**Validates**: Requirement 4.4

#### Test 3.5: Invalidate Out of FOV Target
**Given**: An entity outside the FOV angle
**When**: isTargetValid is called
**Then**: Should return false

**Validates**: Requirement 4.5

#### Test 3.6: Validate Null Target
**Given**: A null target
**When**: isTargetValid is called
**Then**: Should return false

**Validates**: Requirements 4.3, 4.4, 4.5

### Test Suite 4: Priority Mode Integration with Target Locking

#### Test 4.1: Distance Priority with Single Target
**Given**: Current target at 5 blocks, new closer target at 3 blocks
**When**: selectTarget is called with SINGLE_TARGET mode and DISTANCE priority
**Then**: Current target should be maintained (not switched to closer target)

**Validates**: Requirements 1.3, 4.1

#### Test 4.2: Distance Priority with Switch Target
**Given**: Current target at 5 blocks, new closer target at 3 blocks
**When**: selectTarget is called with SWITCH_TARGET mode and DISTANCE priority
**Then**: Should switch to the closer target

**Validates**: Requirements 1.3, 4.2

#### Test 4.3: Health Priority with Single Target
**Given**: Current target with 10 health, new target with 5 health
**When**: selectTarget is called with SINGLE_TARGET mode and HEALTH priority
**Then**: Current target should be maintained

**Validates**: Requirements 1.4, 4.1

#### Test 4.4: FOV Priority with Single Target
**Given**: Current target at 30 degrees from crosshair, new target at 10 degrees
**When**: selectTarget is called with SINGLE_TARGET mode and FOV priority
**Then**: Current target should be maintained

**Validates**: Requirements 1.5, 4.1

### Test Suite 5: Edge Cases

#### Test 5.1: Empty Candidates List
**Given**: Empty candidates list
**When**: selectTarget is called
**Then**: Should return null

**Validates**: Requirements 4.1, 4.2

#### Test 5.2: Null Candidates List
**Given**: Null candidates list
**When**: selectTarget is called
**Then**: Should return null

**Validates**: Requirements 4.1, 4.2

#### Test 5.3: Single Candidate Equals Current Target
**Given**: Single candidate that is the current target
**When**: selectTarget is called with SINGLE_TARGET mode
**Then**: Should return the current target

**Validates**: Requirement 4.1

## Test Implementation Notes

### Mock Requirements
- Mock MinecraftClient and player entity
- Mock LivingEntity with configurable health, position, and state
- Mock entity bounding boxes for FOV calculations

### Test Data Setup
- Create helper methods to generate mock entities at specific positions
- Create helper methods to set player position and rotation
- Use realistic Minecraft coordinate values

### Assertions
- Verify correct target is returned
- Verify target validation logic
- Verify priority mode selection logic
- Verify mode-specific behavior (Single vs Switch)

## Manual Testing Checklist

After unit tests pass, perform manual testing in-game:

1. [ ] Enable aimbot with Single Target mode
2. [ ] Verify lock maintains on same target while moving
3. [ ] Verify lock clears when target dies
4. [ ] Verify lock clears when target moves out of range
5. [ ] Verify lock clears when target moves out of FOV
6. [ ] Switch to Switch Target mode
7. [ ] Verify target changes when better priority target appears
8. [ ] Test all priority modes (Distance, Health, FOV, Last Damaged)
9. [ ] Test with multiple entities in range
10. [ ] Test with no entities in range

## Test Results

### Unit Test Results
- [ ] All Single Target mode tests pass
- [ ] All Switch Target mode tests pass
- [ ] All target validation tests pass
- [ ] All priority integration tests pass
- [ ] All edge case tests pass

### Manual Test Results
- [ ] Single Target mode works correctly in-game
- [ ] Switch Target mode works correctly in-game
- [ ] Target validation works correctly in-game
- [ ] All priority modes work correctly in-game

## Conclusion

The target locking logic implementation should be verified through both automated unit tests and manual in-game testing. All requirements (4.1-4.5) must be validated before marking this task as complete.

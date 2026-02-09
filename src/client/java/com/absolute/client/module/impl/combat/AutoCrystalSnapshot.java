package com.absolute.client.module.impl.combat;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public record AutoCrystalSnapshot(
                                                                                        long tickId,
                                                                                        int selfId,
                                                                                        Vec3d eyePos,
                                                                                        BlockPos playerPos,
                                                                                        double placeRange,
                                                                                        double breakRange,
                                                                                        double minDamage,
                                                                                        boolean assumeBestArmor,
                                                                                        Difficulty difficulty,
                                                                                        boolean scalesWithDifficulty,
                                                                                        World level,
                                                                                        TargetData[] targets,
                                                                                        BlockPos[] candidatePos) {

                                            public static class AsyncDebugInfo {
                                                                                        public long startNs;
                                                                                        public long tickId;
                                                                                        public int targetsTotal;
                                                                                        public int targetsValid;
                                                                                        public int candidatesBadBase;
                                                                                        public int candidatesNotAir;
                                                                                        public int candidatesOutPlaceRange;
                                                                                        public int candidatesOutBreakRange;
                                                                                        public int candidatesBlocked;
                                                                                        public int candidatesTotal;
                                                                                        public int dmgRejectedSelf;
                                                                                        public int dmgRejectedNoSelfPop;
                                                                                        public int dmgRejectedMin;
                                                                                        public int bestFound;

                                                                                        public AsyncDebugInfo(long tickId) {
                                                                                                                                    this.tickId = tickId;
                                                                                                                                    this.startNs = System.nanoTime();
                                                                                        }

                                                                                        public String buildMessage(float ms) {
                                                                                                                                    return String.format("Async calc took %.2fms", ms);
                                                                                        }
                                            }

                                            public record TargetData(
                                                                                                                                    int id,
                                                                                                                                    Vec3d pos,
                                                                                                                                    Box box,
                                                                                                                                    float armor,
                                                                                                                                    float toughness,
                                                                                                                                    int resistanceAmp,
                                                                                                                                    int armorMask,
                                                                                                                                    int prot,
                                                                                                                                    int blastProt,
                                                                                                                                    float health,
                                                                                                                                    float absorption,
                                                                                                                                    boolean armorBroken) {
                                            }
}

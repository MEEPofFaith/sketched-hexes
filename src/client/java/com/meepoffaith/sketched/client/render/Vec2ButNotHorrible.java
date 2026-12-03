package com.meepoffaith.sketched.client.render;

import net.minecraft.world.phys.Vec2;

import java.util.Objects;

// Mojank what the fu-
public class Vec2ButNotHorrible extends Vec2{
    public Vec2ButNotHorrible(float f, float g){
        super(f, g);
    }

    public Vec2ButNotHorrible(Vec2 v){
        this(v.x, v.y);
    }

    @Override
    public boolean equals(Object other){
        if(other instanceof Vec2 otherVec) return equals(otherVec);
        return false;
    }

    @Override
    public int hashCode(){
        return Objects.hash(x, y);
    }
}

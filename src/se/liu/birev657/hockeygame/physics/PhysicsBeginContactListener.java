package se.liu.birev657.hockeygame.physics;

import com.badlogic.gdx.physics.box2d.Contact;

public interface PhysicsBeginContactListener
{
    public void beginContact(Contact contact);
}

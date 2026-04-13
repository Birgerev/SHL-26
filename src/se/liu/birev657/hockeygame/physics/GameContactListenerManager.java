package se.liu.birev657.hockeygame.physics;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Manifold;

import java.util.ArrayList;
import java.util.List;

public class GameContactListenerManager implements ContactListener
{
    public final List<PhysicsBeginContactListener> beginContactListeners = new ArrayList<>();
    public final List<PhysicsBeginContactListener> endContactListeners = new ArrayList<>();

    @Override public void beginContact(final Contact contact) {
	for (PhysicsBeginContactListener listener : beginContactListeners)
	    listener.beginContact(contact);
    }

    @Override public void endContact(final Contact contact) {
	for (PhysicsBeginContactListener listener : endContactListeners)
	    listener.beginContact(contact);
    }

    @Override public void preSolve(final Contact contact, final Manifold manifold) {}

    @Override public void postSolve(final Contact contact, final ContactImpulse contactImpulse) {}
}

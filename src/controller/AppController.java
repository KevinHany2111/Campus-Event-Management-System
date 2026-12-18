package controller;

import java.util.List;

import model.entity.Event;
import model.entity.EventStatus;
import model.entity.Notification;
import model.entity.Person;
import model.entity.Role;
import model.facade.CampusEventFacade;
import view.IEventView;
import view.IViewListener;

public class AppController implements IViewListener
{
    private IEventView view;
    private CampusEventFacade eventFacade;
    private Person currentUser;

    public AppController(IEventView view, CampusEventFacade eventFacade)
    {
        this.eventFacade = eventFacade;
        this.view = view;
    }

    public void run()
    {
        view.setListener(this);
        view.showAuthScreen();
    }
    
    public Person getCurrentUser()
    {
        return currentUser;
    }
    

    @Override
    public void onSignUp(String name, String email, String password, Role role, String extraInfo)
    {
        try
        {
            currentUser = eventFacade.signUp(name, email, password, role, extraInfo);
        }
        catch(IllegalArgumentException | IllegalStateException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage());
            
            return;
        }

        view.showMainScreen(currentUser);
        view.displayEvents(eventFacade.getAllEvents());
    }

    @Override
    public void onLogin(String email, String password)
    {
        try
        {
            currentUser = eventFacade.login(email, password);
        }
        catch(IllegalArgumentException | IllegalStateException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage());
            
            return;
        }

        view.showMainScreen(currentUser);
        view.displayEvents(eventFacade.getAllEvents());
    }
    
    @Override
    public void onLogout()
    {
        currentUser = null;   
        view.showAuthScreen();
    }
    
    @Override
    public void onViewEvents()
    {
        view.displayEvents(eventFacade.getAllEvents());
    }

    @Override
    public void onViewNotifications()
    {
        try
        {
            List<Notification> notifs = eventFacade.getNotifications(currentUser);
            view.displayNotifications(notifs);
        }
        catch(IllegalArgumentException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage()); 
        }
    }

    @Override
    public void onViewParticipants(int eventId)
    {
        try
        {
            List<Person> partis = eventFacade.getRegisteredParticipants(currentUser, eventId);
            view.displayParticipants(eventId, partis);
        }
        catch(IllegalArgumentException | IllegalStateException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage()); 
        }
    }

    @Override
    public void onRegister(int eventId)
    {
        try
        {
            String msg = eventFacade.registerForEvent(currentUser, eventId);
            view.displayEvents(eventFacade.getAllEvents());
            view.showMessage(msg);
        }
        catch(IllegalArgumentException | IllegalStateException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage()); 
        }
    }

    @Override
    public void onUnregister(int eventId)
    {
        try
        {
            String msg = eventFacade.unregisterFromEvent(currentUser, eventId);
            view.displayEvents(eventFacade.getAllEvents());
            view.showMessage(msg);
        }
        catch(IllegalArgumentException | IllegalStateException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage()); 
        }
    }

    @Override
    public void onAddEvent(String title, String date, String location, int capacity, boolean hasWaitingList)
    {
        try
        {
            Event created = eventFacade.addEvent(currentUser, title, date, location, capacity, hasWaitingList);
            view.displayEvents(eventFacade.getAllEvents());
            view.showMessage("Event '" + created.getTitle() + "' was created with ID " + created.getId() + ".");
        }
        catch(IllegalArgumentException | IllegalStateException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage()); 
        }
    }

    @Override
    public void onUpdateEvent(int eventId, String title, String date, String location, EventStatus newStatus)
    {
        try
        {
            eventFacade.updateEvent(currentUser, eventId, title, date, location, newStatus);
            view.displayEvents(eventFacade.getAllEvents());
            view.showMessage("Event " + eventId + " was updated.");
        }
        catch(IllegalArgumentException | IllegalStateException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage()); 
        }
    }

    @Override
    public void onCancelEvent(int eventId)
    {
        try
        {
            eventFacade.cancelEvent(currentUser, eventId);
            view.displayEvents(eventFacade.getAllEvents());
            view.showMessage("Event " + eventId + " was cancelled.");
        }
        catch(IllegalArgumentException | IllegalStateException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage()); 
        }
    }

    @Override
    public void onManagerRegister(int eventId, int targetUserId, String message)
    {
        try
        {
            eventFacade.managerRegisterParticipant(currentUser, eventId, targetUserId, message);
            view.displayEvents(eventFacade.getAllEvents());

            view.displayParticipants(eventId, eventFacade.getRegisteredParticipants(currentUser, eventId));
            view.showMessage("Participant " + targetUserId + " was registered for event " + eventId + ".");
        }
        catch(IllegalArgumentException | IllegalStateException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage()); 
        }
    }

    @Override
    public void onManagerUnregister(int eventId, int targetUserId, String message)
    {
        try
        {
            eventFacade.managerUnregisterParticipant(currentUser, eventId, targetUserId, message);
            view.displayEvents(eventFacade.getAllEvents());

            view.displayParticipants(eventId, eventFacade.getRegisteredParticipants(currentUser, eventId));
            view.showMessage("Participant " + targetUserId + " was removed from event " + eventId + ".");
        }
        catch(IllegalArgumentException | IllegalStateException e)
        {
            System.out.println(e.getMessage());
            view.showError(e.getMessage()); 
        }
    }
}

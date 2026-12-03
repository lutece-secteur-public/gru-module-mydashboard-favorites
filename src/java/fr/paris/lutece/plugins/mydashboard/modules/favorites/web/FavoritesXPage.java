/*
 * Copyright (c) 2002-2026, Mairie de Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.mydashboard.modules.favorites.web;

import java.util.Comparator;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoriteService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoritesSubscriptionProviderService;
import fr.paris.lutece.plugins.subscribe.business.Subscription;
import fr.paris.lutece.plugins.subscribe.business.SubscriptionFilter;
import fr.paris.lutece.plugins.subscribe.service.SubscriptionService;
import fr.paris.lutece.portal.service.security.ISecurityTokenService;
import fr.paris.lutece.portal.service.security.LuteceUser;
import fr.paris.lutece.portal.service.security.SecurityService;
import fr.paris.lutece.portal.util.mvc.commons.annotations.Action;
import fr.paris.lutece.portal.util.mvc.commons.annotations.View;
import fr.paris.lutece.portal.util.mvc.xpage.MVCApplication;
import fr.paris.lutece.portal.util.mvc.xpage.annotations.Controller;
import fr.paris.lutece.portal.web.xpages.XPage;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * The AJAX actions of the favorites dashboard component: add, remove and order the favorites of the user. Each action
 * needs the security token the component gave (or the previous answer of the same action), and answers the next one.
 */
@RequestScoped
@Named( "favorites.xpage." + FavoritesXPage.XPAGE_NAME )
@Controller( xpageName = FavoritesXPage.XPAGE_NAME, securityTokenEnabled = true )
public class FavoritesXPage extends MVCApplication
{
    /** XPage name */
    public static final String XPAGE_NAME = "favorites";

    /** Actions */
    public static final String ACTION_DELETE_FAVORITE = "delete_favorite";
    public static final String ACTION_ADD_FAVORITE = "add_favorite";
    public static final String ACTION_SET_ORDER_FAVORITE = "set_order";

    private static final long serialVersionUID = 1L;

    // View
    private static final String VIEW_FIRST_FAVORITES = "first_favorites";

    // Parameters
    private static final String PARAMETER_FAVORITE = "favorite";
    private static final String PARAMETER_NEW_ORDER_FAVORITE = "newOrder";

    // Constants
    private static final String SUBSCRIPTION_KEY = "favorite_key";
    private static final String MESSAGE_NOT_AUTHENTICATED = "user not authenticated";

    @Inject
    private SubscriptionService _subscriptionService;

    @Inject
    private FavoriteService _favoriteService;

    @Inject
    private FavoritesSubscriptionProviderService _favoritesSubscriptionProvider;

    @Inject
    private ISecurityTokenService _securityTokenService;

    @Inject
    @ConfigProperty( name = "favorites.menu.numberOfFavorites.show", defaultValue = "4" )
    private int _nNumberOfFavorites;

    /**
     * Adds a favorite to the user
     *
     * @param request
     *            the request
     * @return the JSON answer
     */
    @Action( ACTION_ADD_FAVORITE )
    public XPage doAddFavorite( HttpServletRequest request )
    {
        String strNextToken = _securityTokenService.getToken( request, ACTION_ADD_FAVORITE );
        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );

        if ( user == null )
        {
            return responseJSON( AjaxActionResponse.build( false, MESSAGE_NOT_AUTHENTICATED, strNextToken ) );
        }

        String strIdFavorite = request.getParameter( PARAMETER_FAVORITE );

        if ( StringUtils.isNumeric( strIdFavorite ) && findUserFavorites( user, strIdFavorite ).isEmpty( ) )
        {
            Subscription sub = new Subscription( );
            sub.setIdSubscribedResource( strIdFavorite );
            sub.setSubscriptionProvider( _favoritesSubscriptionProvider.getProviderName( ) );
            sub.setSubscriptionKey( SUBSCRIPTION_KEY );
            _subscriptionService.createSubscription( sub, user );

            return responseJSON( AjaxActionResponse.build( true, "favorite added", strNextToken ) );
        }

        return responseJSON( AjaxActionResponse.build( false, "favorite exist or not found id: " + strIdFavorite, strNextToken ) );
    }

    /**
     * Removes a favorite of the user
     *
     * @param request
     *            the request
     * @return the JSON answer
     */
    @Action( ACTION_DELETE_FAVORITE )
    public XPage deleteFavorite( HttpServletRequest request )
    {
        String strNextToken = _securityTokenService.getToken( request, ACTION_DELETE_FAVORITE );
        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );

        if ( user == null )
        {
            return responseJSON( AjaxActionResponse.build( false, MESSAGE_NOT_AUTHENTICATED, strNextToken ) );
        }

        String strIdFavoriteToDelete = request.getParameter( PARAMETER_FAVORITE );
        List<Subscription> listSubscriptionFavorites = StringUtils.isNotEmpty( strIdFavoriteToDelete ) ? findUserFavorites( user, strIdFavoriteToDelete )
                : List.of( );

        if ( listSubscriptionFavorites.isEmpty( ) )
        {
            return responseJSON( AjaxActionResponse.build( false, "no favorite found for id " + strIdFavoriteToDelete, strNextToken ) );
        }

        for ( Subscription sub : listSubscriptionFavorites )
        {
            _subscriptionService.removeSubscription( sub, false );
        }

        return responseJSON( AjaxActionResponse.build( true, "favorite deleted", strNextToken ) );
    }

    /**
     * Moves a favorite of the user to a new position
     *
     * @param request
     *            the request
     * @return the JSON answer
     */
    @Action( ACTION_SET_ORDER_FAVORITE )
    public XPage setOrderFavorite( HttpServletRequest request )
    {
        String strNextToken = _securityTokenService.getToken( request, ACTION_SET_ORDER_FAVORITE );
        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );

        if ( user == null )
        {
            return responseJSON( AjaxActionResponse.build( false, MESSAGE_NOT_AUTHENTICATED, strNextToken ) );
        }

        String strIdFavorite = request.getParameter( PARAMETER_FAVORITE );
        String strNewOrder = request.getParameter( PARAMETER_NEW_ORDER_FAVORITE );

        if ( StringUtils.isNumeric( strIdFavorite ) && StringUtils.isNumeric( strNewOrder ) )
        {
            List<Subscription> listSubscriptionFavorites = findUserFavorites( user, null );
            Subscription subToSet = getSubscriptionToSet( strIdFavorite, listSubscriptionFavorites );

            if ( subToSet == null )
            {
                return responseJSON( AjaxActionResponse.build( false, "no favorite found for id " + strIdFavorite, strNextToken ) );
            }

            setOrder( listSubscriptionFavorites, strNewOrder, subToSet );

            return responseJSON( AjaxActionResponse.build( true, null, strNextToken ) );
        }

        return responseJSON( AjaxActionResponse.build( false, null, strNextToken ) );
    }

    /**
     * The first favorites of the user, in JSON
     *
     * @param request
     *            the request
     * @return the JSON answer
     */
    @View( VIEW_FIRST_FAVORITES )
    public XPage getFirstFavorites( HttpServletRequest request )
    {
        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );

        if ( user != null )
        {
            return responseJSON( AjaxActionResponse.toJson( _favoriteService.getLastFavoritesJson( user.getName( ), _nNumberOfFavorites ) ) );
        }

        return responseJSON( "{}" );
    }

    /**
     * The favorites subscriptions of the user
     *
     * @param user
     *            the user
     * @param strIdFavorite
     *            the favorite, null for all of them
     * @return the subscriptions
     */
    private List<Subscription> findUserFavorites( LuteceUser user, String strIdFavorite )
    {
        SubscriptionFilter sFilter = new SubscriptionFilter( );
        sFilter.setIdSubscriber( user.getName( ) );
        sFilter.setSubscriptionProvider( _favoritesSubscriptionProvider.getProviderName( ) );

        if ( strIdFavorite != null )
        {
            sFilter.setIdSubscribedResource( strIdFavorite );
        }

        return _subscriptionService.findByFilter( sFilter );
    }

    /**
     * Sets the new order of the subscriptions
     *
     * @param listSubscriptionFavorites
     *            the subscriptions of the user
     * @param strNewOrder
     *            the new position of the subscription to move
     * @param subToSet
     *            the subscription to move
     */
    private void setOrder( List<Subscription> listSubscriptionFavorites, String strNewOrder, Subscription subToSet )
    {
        int newOrder = Integer.parseInt( strNewOrder );
        // Sort by ascending order
        listSubscriptionFavorites.sort( Comparator.comparingInt( Subscription::getOrder ) );
        // Remove the subscription to move
        listSubscriptionFavorites.removeIf( sub -> sub.getIdSubscribedResource( ).equals( subToSet.getIdSubscribedResource( ) ) );
        // Keep the requested position in the valid bounds
        newOrder = Math.max( 1, Math.min( newOrder, listSubscriptionFavorites.size( ) + 1 ) );
        // Insert the subscription at its new position
        listSubscriptionFavorites.add( newOrder - 1, subToSet );

        // Renumber the subscriptions
        int order = 1;

        for ( Subscription sub : listSubscriptionFavorites )
        {
            sub.setOrder( order++ );
            _subscriptionService.setSubscription( sub );
        }
    }

    /**
     * Finds the subscription of a favorite
     *
     * @param strIdFavorite
     *            the favorite
     * @param listSubscriptionFavorites
     *            the subscriptions
     * @return the subscription, null when none
     */
    private Subscription getSubscriptionToSet( String strIdFavorite, List<Subscription> listSubscriptionFavorites )
    {
        for ( Subscription sub : listSubscriptionFavorites )
        {
            if ( sub.getIdSubscribedResource( ).equals( strIdFavorite ) )
            {
                return sub;
            }
        }

        return null;
    }
}

/*
 * Copyright (c) 2002-2015, Mairie de Paris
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

import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoriteService;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoritesSubscriptionProviderService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.Favorite;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.util.UrlUtil;
import fr.paris.lutece.plugins.mydashboard.service.MyDashboardComponent;
import fr.paris.lutece.portal.service.i18n.I18nService;
import fr.paris.lutece.portal.service.template.AppTemplateService;
import fr.paris.lutece.portal.web.l10n.LocaleService;
import fr.paris.lutece.util.html.HtmlTemplate;
import fr.paris.lutece.plugins.subscribe.business.SubscriptionFilter;
import fr.paris.lutece.plugins.subscribe.business.Subscription;
import fr.paris.lutece.plugins.subscribe.service.SubscriptionService;
import fr.paris.lutece.portal.service.html.EncodingService;
import fr.paris.lutece.portal.service.security.LuteceUser;
import fr.paris.lutece.portal.service.security.SecurityService;
import java.util.ArrayList;
import fr.paris.lutece.portal.service.security.ISecurityTokenService;
import jakarta.inject.Inject;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

@ApplicationScoped
@Named( MyDashboardFavoritesComponent.DASHBOARD_COMPONENT_ID )
public class MyDashboardFavoritesComponent extends MyDashboardComponent
{
    @Inject
    private ISecurityTokenService _securityTokenService;

    @Inject
    private SubscriptionService _subscriptionService;

    @Inject
    private FavoriteService _favoriteService;

    @Inject
    private FavoritesSubscriptionProviderService _favoritesSubscriptionProvider;

    /** The component id and CDI name, kept from the v7 Spring context */
    public static final String DASHBOARD_COMPONENT_ID = "mydashboard.myDashboardComponentFavorite";
    private static final String MESSAGE_DASHBOARD_COMPONENT_DESCRIPTION = "module.mydashboard.favorites.component.description";
    private static final String TEMPLATE_DASHBOARD_COMPONENT = "skin/plugins/mydashboard/modules/favorites/favorites_component.html";
    
    //Subscription providers 

    //Markers
    private static final String MARK_FAVORITES_CHECKED_LIST = "favorites_checked_list";
    private static final String MARK_FAVORITES_LIST = "favorites_list";
    /** Mark of the security token of the first call of the action add_favorite */
    public static final String MARK_TOKEN_ADD_FAVORITE = "token_add_favorite";
    /** Mark of the security token of the first call of the action delete_favorite */
    public static final String MARK_TOKEN_DELETE_FAVORITE = "token_delete_favorite";
    /** Mark of the security token of the first call of the action set_order */
    public static final String MARK_TOKEN_SET_ORDER = "token_set_order";
    private static final String MARK_REDIRECT_URL = "redirect_url";
    
    private static final String PARAMETER_ALL = "all";
    private static final String PARAMETER_CATEGORY_CODE = "cat";

    @Override
    public String getDashboardData( HttpServletRequest request )  
    {
        Map<String, Object> model = new HashMap<>(  );
        
        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );
        //research by filter on user guid and for favorites provider
        SubscriptionFilter sFilter = new SubscriptionFilter( );
        sFilter.setIdSubscriber( user.getName( ) );
        sFilter.setSubscriptionProvider( _favoritesSubscriptionProvider.getProviderName( ) );
        List<Subscription> listFavoritesSubscription = _subscriptionService.findByFilter( sFilter );  
        //get favorites about those subscriptions
        List<Favorite> listFavoritesSuscribed = new ArrayList<>( );
        String strCategoryCode = request.getParameter( PARAMETER_CATEGORY_CODE );
        List<Favorite> favoritesList = new ArrayList<>( );
        if ( strCategoryCode != null )
        {
            if ( PARAMETER_ALL.equals( strCategoryCode ) )
            {
                favoritesList = _favoriteService.findAllActivatedFavorites( );
            }
            else
            {
                favoritesList = _favoriteService.findAllActivatedFavoritesByCode( strCategoryCode );
            }
        }
        for ( Subscription sub : listFavoritesSubscription )
        {
            for ( Favorite favorite : favoritesList )
            {
                if ( String.valueOf( favorite.getId( ) ).equals( sub.getIdSubscribedResource( ) ) && ( PARAMETER_ALL.equals( strCategoryCode ) || ( favorite.getCategoryCode( ) != null && favorite.getCategoryCode( ).equals( strCategoryCode ) ) ) )
                {
                    favorite.setOrder( sub.getOrder( ) );
                    listFavoritesSuscribed.add( favorite );
                }
            }
        }

        model.put( MARK_FAVORITES_CHECKED_LIST, listFavoritesSuscribed );
        model.put( MARK_FAVORITES_LIST , favoritesList );
        model.put( MARK_TOKEN_ADD_FAVORITE, _securityTokenService.getToken( request, FavoritesXPage.ACTION_ADD_FAVORITE ) );
        model.put( MARK_TOKEN_DELETE_FAVORITE, _securityTokenService.getToken( request, FavoritesXPage.ACTION_DELETE_FAVORITE ) );
        model.put( MARK_TOKEN_SET_ORDER, _securityTokenService.getToken( request, FavoritesXPage.ACTION_SET_ORDER_FAVORITE ) );
        model.put( MARK_REDIRECT_URL, EncodingService.encodeUrl( UrlUtil.getFullUrl( request ) ) );

        HtmlTemplate template = AppTemplateService.getTemplate( TEMPLATE_DASHBOARD_COMPONENT, LocaleService.getDefault( ), model );

        return template.getHtml( );
    }
    


    @Override
    public String getComponentId( )
    {
        return DASHBOARD_COMPONENT_ID;
    }

    @Override
    public String getComponentDescription( Locale locale )
    {
        return I18nService.getLocalizedString( MESSAGE_DASHBOARD_COMPONENT_DESCRIPTION, locale );
    }

}

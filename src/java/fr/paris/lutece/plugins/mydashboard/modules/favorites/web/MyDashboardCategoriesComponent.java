/*
 * Copyright (c) 2002-2024, Mairie de Paris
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.Category;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.CategoryHome;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.Favorite;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.CategoriesSubscriptionProviderService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoriteService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoritesSubscriptionProviderService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.util.UrlUtil;
import fr.paris.lutece.plugins.mydashboard.service.MyDashboardComponent;
import fr.paris.lutece.plugins.subscribe.business.Subscription;
import fr.paris.lutece.plugins.subscribe.business.SubscriptionFilter;
import fr.paris.lutece.plugins.subscribe.service.SubscriptionService;
import fr.paris.lutece.portal.service.html.EncodingService;
import fr.paris.lutece.portal.service.i18n.I18nService;
import fr.paris.lutece.portal.service.security.LuteceUser;
import fr.paris.lutece.portal.service.security.SecurityService;
import fr.paris.lutece.portal.service.template.AppTemplateService;
import fr.paris.lutece.portal.service.util.AppLogService;
import fr.paris.lutece.portal.web.l10n.LocaleService;
import fr.paris.lutece.util.html.HtmlTemplate;
import fr.paris.lutece.portal.service.security.ISecurityTokenService;
import jakarta.inject.Inject;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

@ApplicationScoped
@Named( MyDashboardCategoriesComponent.DASHBOARD_COMPONENT_ID )
public class MyDashboardCategoriesComponent extends MyDashboardComponent
{
    @Inject
    private ISecurityTokenService _securityTokenService;

    @Inject
    private SubscriptionService _subscriptionService;

    @Inject
    private FavoriteService _favoriteService;

    @Inject
    private CategoriesSubscriptionProviderService _categoriesSubscriptionProvider;

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    
    /** The component id and CDI name, kept from the v7 Spring context */
    public static final String DASHBOARD_COMPONENT_ID = "mydashboard.myDashboardComponentFavoriteCategories";
    private static final String MESSAGE_DASHBOARD_COMPONENT_DESCRIPTION = "module.mydashboard.favorites.categories.component.description";
    private static final String TEMPLATE_DASHBOARD_COMPONENT = "skin/plugins/mydashboard/modules/favorites/categories_component.html";
    
    private static final String MARK_CATEGORIES_CHECKED_LIST = "categories_checked_list";
    private static final String MARK_CATEGORIES_LIST = "categories_list";
    /** Mark of the security token of the first call of the action add_category */
    public static final String MARK_TOKEN_ADD_CATEGORY = "token_add_category";
    /** Mark of the security token of the first call of the action delete_category */
    public static final String MARK_TOKEN_DELETE_CATEGORY = "token_delete_category";
    private static final String MARK_REDIRECT_URL = "redirect_url";

    @Override
    public String getComponentDescription( Locale locale )
    {
        return I18nService.getLocalizedString( MESSAGE_DASHBOARD_COMPONENT_DESCRIPTION, locale );
    }

    @Override
    public String getComponentId( )
    {
        return DASHBOARD_COMPONENT_ID;
    }

    @Override
    public String getDashboardData( HttpServletRequest request )
    {
        Map<String, Object> model = new HashMap<>(  );
        
        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );
        //research by filter on user guid and for favorites provider
        SubscriptionFilter sFilter = new SubscriptionFilter( );
        sFilter.setIdSubscriber( user.getName( ) );
        sFilter.setSubscriptionProvider( _categoriesSubscriptionProvider.getProviderName( ) );
        List<Subscription> listCategories = _subscriptionService.findByFilter( sFilter );
        //get favorite categories about those subscriptions
        List<Category> listCategoriesSuscribed = new ArrayList<>( );
        for ( Subscription sub : listCategories )
        {
            try
            {
                int idCategory = Integer.parseInt( sub.getIdSubscribedResource( ) );
                Category category = CategoryHome.findByPrimaryKey( idCategory );
                if ( category != null )
                {
                    listCategoriesSuscribed.add( category );
                }
            }
            catch ( NumberFormatException e )
            {
                AppLogService.error( "Error with category id format for category with id: {}", sub.getIdSubscribedResource( ), e );
            }
        }

        model.put( MARK_CATEGORIES_CHECKED_LIST, listCategoriesSuscribed );
        model.put( MARK_CATEGORIES_LIST , _favoriteService.findAllCategories( ) );
        model.put( MARK_TOKEN_ADD_CATEGORY, _securityTokenService.getToken( request, CategoriesXPage.ACTION_ADD_CATEGORY ) );
        model.put( MARK_TOKEN_DELETE_CATEGORY, _securityTokenService.getToken( request, CategoriesXPage.ACTION_DELETE_CATEGORY ) );
        model.put( MARK_REDIRECT_URL, EncodingService.encodeUrl( UrlUtil.getFullUrl( request ) ) );

        HtmlTemplate template = AppTemplateService.getTemplate( TEMPLATE_DASHBOARD_COMPONENT, LocaleService.getDefault( ), model );

        return template.getHtml( );
    }
}

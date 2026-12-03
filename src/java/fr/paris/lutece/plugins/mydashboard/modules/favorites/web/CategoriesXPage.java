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

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.Category;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.CategoryHome;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.CategoriesSubscriptionProviderService;
import fr.paris.lutece.plugins.subscribe.business.Subscription;
import fr.paris.lutece.plugins.subscribe.business.SubscriptionFilter;
import fr.paris.lutece.plugins.subscribe.service.SubscriptionService;
import fr.paris.lutece.portal.service.security.ISecurityTokenService;
import fr.paris.lutece.portal.service.security.LuteceUser;
import fr.paris.lutece.portal.service.security.SecurityService;
import fr.paris.lutece.portal.util.mvc.commons.annotations.Action;
import fr.paris.lutece.portal.util.mvc.xpage.MVCApplication;
import fr.paris.lutece.portal.util.mvc.xpage.annotations.Controller;
import fr.paris.lutece.portal.web.xpages.XPage;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * The AJAX actions of the categories dashboard component: the user follows or stops following a category. Each action
 * needs the security token the component gave (or the previous answer of the same action), and answers the next one.
 */
@RequestScoped
@Named( "favorites.xpage." + CategoriesXPage.XPAGE_NAME )
@Controller( xpageName = CategoriesXPage.XPAGE_NAME, securityTokenEnabled = true )
public class CategoriesXPage extends MVCApplication
{
    /** XPage name */
    public static final String XPAGE_NAME = "categories";

    /** Actions */
    public static final String ACTION_ADD_CATEGORY = "add_category";
    public static final String ACTION_DELETE_CATEGORY = "delete_category";

    private static final long serialVersionUID = 1L;

    // Parameters
    private static final String PARAMETER_CATEGORY = "category";

    // Constants
    private static final String SUBSCRIPTION_KEY = "category_key";
    private static final String MESSAGE_NOT_AUTHENTICATED = "user not authenticated";

    @Inject
    private SubscriptionService _subscriptionService;

    @Inject
    private CategoriesSubscriptionProviderService _categoriesSubscriptionProvider;

    @Inject
    private ISecurityTokenService _securityTokenService;

    /**
     * The user follows a category
     *
     * @param request
     *            the request
     * @return the JSON answer
     */
    @Action( ACTION_ADD_CATEGORY )
    public XPage doAddCategory( HttpServletRequest request )
    {
        String strNextToken = _securityTokenService.getToken( request, ACTION_ADD_CATEGORY );
        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );

        if ( user == null )
        {
            return responseJSON( AjaxActionResponse.build( false, MESSAGE_NOT_AUTHENTICATED, strNextToken ) );
        }

        String strIdCategory = request.getParameter( PARAMETER_CATEGORY );
        Category category = StringUtils.isNumeric( strIdCategory ) ? CategoryHome.findByPrimaryKey( Integer.parseInt( strIdCategory ) ) : null;

        if ( category != null && findUserCategories( user, strIdCategory ).isEmpty( ) )
        {
            Subscription sub = new Subscription( );
            sub.setIdSubscribedResource( strIdCategory );
            sub.setSubscriptionProvider( _categoriesSubscriptionProvider.getProviderName( ) );
            sub.setSubscriptionKey( SUBSCRIPTION_KEY );
            _subscriptionService.createSubscription( sub, user );

            return responseJSON( AjaxActionResponse.build( true, "category added", strNextToken ) );
        }

        return responseJSON( AjaxActionResponse.build( false, "category exist or not found id: " + strIdCategory, strNextToken ) );
    }

    /**
     * The user stops following a category
     *
     * @param request
     *            the request
     * @return the JSON answer
     */
    @Action( ACTION_DELETE_CATEGORY )
    public XPage deleteCategory( HttpServletRequest request )
    {
        String strNextToken = _securityTokenService.getToken( request, ACTION_DELETE_CATEGORY );
        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );

        if ( user == null )
        {
            return responseJSON( AjaxActionResponse.build( false, MESSAGE_NOT_AUTHENTICATED, strNextToken ) );
        }

        String strIdCategoryToDelete = request.getParameter( PARAMETER_CATEGORY );
        List<Subscription> listSubscriptionCategories = StringUtils.isNotEmpty( strIdCategoryToDelete ) ? findUserCategories( user, strIdCategoryToDelete )
                : List.of( );

        if ( listSubscriptionCategories.isEmpty( ) )
        {
            return responseJSON( AjaxActionResponse.build( false, "no category found for id " + strIdCategoryToDelete, strNextToken ) );
        }

        for ( Subscription sub : listSubscriptionCategories )
        {
            _subscriptionService.removeSubscription( sub, false );
        }

        return responseJSON( AjaxActionResponse.build( true, "category deleted", strNextToken ) );
    }

    /**
     * The subscriptions of the user to a category
     *
     * @param user
     *            the user
     * @param strIdCategory
     *            the category
     * @return the subscriptions
     */
    private List<Subscription> findUserCategories( LuteceUser user, String strIdCategory )
    {
        SubscriptionFilter sFilter = new SubscriptionFilter( );
        sFilter.setIdSubscriber( user.getName( ) );
        sFilter.setIdSubscribedResource( strIdCategory );
        sFilter.setSubscriptionProvider( _categoriesSubscriptionProvider.getProviderName( ) );

        return _subscriptionService.findByFilter( sFilter );
    }
}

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
import org.apache.commons.lang3.math.NumberUtils;

import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.Category;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.CategoryHome;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.Favorite;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.CategoriesSubscriptionProviderService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoriteService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.provider.DemandTypeService;
import fr.paris.lutece.plugins.subscribe.business.Subscription;
import fr.paris.lutece.plugins.subscribe.business.SubscriptionFilter;
import fr.paris.lutece.plugins.subscribe.service.SubscriptionService;
import fr.paris.lutece.portal.service.message.AdminMessage;
import fr.paris.lutece.portal.service.message.AdminMessageService;
import fr.paris.lutece.portal.util.mvc.admin.MVCAdminJspBean;
import fr.paris.lutece.portal.util.mvc.admin.annotations.Controller;
import fr.paris.lutece.portal.util.mvc.commons.annotations.Action;
import fr.paris.lutece.portal.util.mvc.commons.annotations.View;
import fr.paris.lutece.portal.web.cdi.mvc.Models;
import fr.paris.lutece.portal.web.util.IPager;
import fr.paris.lutece.portal.web.util.Pager;
import fr.paris.lutece.util.ReferenceList;
import fr.paris.lutece.util.url.UrlItem;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * This class provides the user interface to manage Category features ( manage, create, modify, remove, associations
 * with the favorites and the demand types )
 */
@SessionScoped
@Named( "favoritesCategoryJspBean" )
@Controller( controllerJsp = "ManageCategories.jsp", controllerPath = "jsp/admin/plugins/mydashboard/modules/favorites/", right = CategoryJspBean.RIGHT_MANAGECATEGORIES, securityTokenEnabled = true )
public class CategoryJspBean extends MVCAdminJspBean
{
    /** Right */
    public static final String RIGHT_MANAGECATEGORIES = "CATEGORIES_MANAGEMENT";

    private static final long serialVersionUID = 1L;

    // Templates
    private static final String TEMPLATE_MANAGE_CATEGORIES = "/admin/plugins/mydashboard/modules/favorites/manage_categories.html";
    private static final String TEMPLATE_CREATE_CATEGORY = "/admin/plugins/mydashboard/modules/favorites/create_category.html";
    private static final String TEMPLATE_MODIFY_CATEGORY = "/admin/plugins/mydashboard/modules/favorites/modify_category.html";

    // Parameters
    private static final String PARAMETER_ID_CATEGORY = "id";
    private static final String PARAMETER_ID_FAVORITE = "idFavorite";
    private static final String PARAMETER_ID_DEMAND_TYPE = "idDemandType";

    // Properties for page titles
    private static final String PROPERTY_PAGE_TITLE_MANAGE_CATEGORIES = "module.mydashboard.favorites.manage_categories.pageTitle";
    private static final String PROPERTY_PAGE_TITLE_MODIFY_CATEGORY = "module.mydashboard.favorites.modify_category.pageTitle";
    private static final String PROPERTY_PAGE_TITLE_CREATE_CATEGORY = "module.mydashboard.favorites.create_category.pageTitle";

    // Properties
    private static final String PROPERTY_DEFAULT_LIST_ITEM_PER_PAGE = "favorites.listItems.itemsPerPage";

    // Markers
    private static final String MARK_CATEGORY_LIST = "category_list";
    private static final String MARK_CATEGORY = "category";
    private static final String MARK_FAVORITES_WITHOUT_CAT = "favoritesWithoutCat";
    private static final String MARK_FAVORITES_ASSOCIATED = "favoritesAssociated";
    private static final String MARK_DEMAND_TYPES_WITHOUT_CAT = "demandTypesWithoutCat";
    private static final String MARK_DEMAND_TYPES_ASSOCIATED = "demandTypesAssociated";

    private static final String JSP_MANAGE_CATEGORIES = "jsp/admin/plugins/mydashboard/modules/favorites/ManageCategories.jsp";

    // Messages
    private static final String MESSAGE_CONFIRM_REMOVE_CATEGORY = "module.mydashboard.favorites.message.confirmRemoveCategory";
    private static final String MESSAGE_CONFIRM_REMOVE_ASSOCIATED_FAVORITE = "module.mydashboard.favorites.message.confirmRemoveAssociatedFavorite";
    private static final String MESSAGE_CONFIRM_REMOVE_ASSOCIATED_DEMAND_TYPE = "module.mydashboard.favorites.message.confirmRemoveAssociatedDemandType";
    private static final String MESSAGE_ERROR_CATEGORY_NOT_FOUND = "module.mydashboard.favorites.message.error.categoryNotFound";

    // Validations
    private static final String VALIDATION_ATTRIBUTES_PREFIX = "module.mydashboard.favorites.model.entity.category.attribute.";

    // Views
    private static final String VIEW_MANAGE_CATEGORIES = "manageCategories";
    private static final String VIEW_CREATE_CATEGORY = "createCategory";
    private static final String VIEW_MODIFY_CATEGORY = "modifyCategory";
    private static final String VIEW_CONFIRM_REMOVE_CATEGORY = "confirmRemoveCategory";
    private static final String VIEW_CONFIRM_REMOVE_ASSOCIATED_FAVORITE = "confirmRemoveAssociatedFavorite";
    private static final String VIEW_CONFIRM_REMOVE_ASSOCIATED_DEMAND_TYPE = "confirmRemoveAssociatedDemandType";

    // Actions
    private static final String ACTION_CREATE_CATEGORY = "createCategory";
    private static final String ACTION_MODIFY_CATEGORY = "modifyCategory";
    private static final String ACTION_REMOVE_CATEGORY = "removeCategory";
    private static final String ACTION_REMOVE_ASSOCIATED_FAVORITE = "removeAssociatedFavorite";
    private static final String ACTION_ASSOCIATE_FAVORITE_CATEGORY = "associateFavoriteCategory";
    private static final String ACTION_REMOVE_ASSOCIATED_DEMAND_TYPE = "removeAssociatedDemandType";
    private static final String ACTION_ASSOCIATE_DEMAND_TYPE_CATEGORY = "associateDemandTypeCategory";

    // Infos
    private static final String INFO_CATEGORY_CREATED = "module.mydashboard.favorites.info.category.created";
    private static final String INFO_CATEGORY_UPDATED = "module.mydashboard.favorites.info.category.updated";
    private static final String INFO_CATEGORY_REMOVED = "module.mydashboard.favorites.info.category.removed";
    private static final String INFO_ASSOCIATION_FAVORITE_CREATED = "module.mydashboard.favorites.info.association.favorite.created";
    private static final String INFO_ASSOCIATION_FAVORITE_REMOVED = "module.mydashboard.favorites.info.association.favorite.removed";
    private static final String INFO_ASSOCIATION_DEMAND_TYPE_CREATED = "module.mydashboard.favorites.info.association.demand_type.created";
    private static final String INFO_ASSOCIATION_DEMAND_TYPE_REMOVED = "module.mydashboard.favorites.info.association.demand_type.removed";

    // Errors
    private static final String ERROR_CATEGORY_CODE_ALREADY_EXIST = "module.mydashboard.favorites.error.category.code.already.exist";
    private static final String ERROR_CATEGORY_DELETE_HAS_FAVORITE = "module.mydashboard.favorites.error.category.delete.still.has.favorite";
    private static final String ERROR_CATEGORY_DELETE_HAS_DEMAND_TYPE = "module.mydashboard.favorites.error.category.delete.still.has.demand_type";

    @Inject
    private Models _models;

    @Inject
    private FavoriteService _favoriteService;

    @Inject
    private DemandTypeService _demandTypeService;

    @Inject
    private SubscriptionService _subscriptionService;

    @Inject
    private CategoriesSubscriptionProviderService _categoriesSubscriptionProvider;

    @Inject
    @Pager( listBookmark = MARK_CATEGORY_LIST, defaultItemsPerPage = PROPERTY_DEFAULT_LIST_ITEM_PER_PAGE, baseUrl = JSP_MANAGE_CATEGORIES )
    private IPager<Category, Category> _pager;

    // Session variable to store working values
    private Category _category;

    /**
     * Build the Manage View
     *
     * @param request
     *            The HTTP request
     * @return The page
     */
    @View( value = VIEW_MANAGE_CATEGORIES, defaultView = true )
    public String getManageCategories( HttpServletRequest request )
    {
        _category = null;
        _pager.withListItem( CategoryHome.getCategoriesList( ) ).populateModels( request, _models, getLocale( ) );

        return getPage( PROPERTY_PAGE_TITLE_MANAGE_CATEGORIES, TEMPLATE_MANAGE_CATEGORIES );
    }

    /**
     * Returns the form to create a category
     *
     * @param request
     *            The Http request
     * @return the html code of the category form
     */
    @View( value = VIEW_CREATE_CATEGORY, securityTokenAction = ACTION_CREATE_CATEGORY )
    public String getCreateCategory( HttpServletRequest request )
    {
        _category = ( _category != null ) ? _category : new Category( );

        _models.put( MARK_CATEGORY, _category );
        _models.put( MARK_FAVORITES_WITHOUT_CAT, _favoriteService.getFavoritesWithoutCategory( ) );
        _models.put( MARK_DEMAND_TYPES_WITHOUT_CAT, _demandTypeService.getDemandTypeServiceProvider( ).getRefListDemandTypeWithoutCategory( ) );

        return getPage( PROPERTY_PAGE_TITLE_CREATE_CATEGORY, TEMPLATE_CREATE_CATEGORY );
    }

    /**
     * Process the data capture form of a new category
     *
     * @param request
     *            The Http Request
     * @return The Jsp URL of the process result
     */
    @Action( ACTION_CREATE_CATEGORY )
    public String doCreateCategory( HttpServletRequest request )
    {
        if ( _category == null )
        {
            _category = new Category( );
        }

        populate( _category, request );

        // Check constraints
        if ( !validateBean( _category, VALIDATION_ATTRIBUTES_PREFIX ) )
        {
            return redirectView( request, VIEW_CREATE_CATEGORY );
        }

        if ( CategoryHome.findByCode( _category.getCode( ) ) != null )
        {
            addError( ERROR_CATEGORY_CODE_ALREADY_EXIST, getLocale( ) );

            return redirectView( request, VIEW_CREATE_CATEGORY );
        }

        CategoryHome.create( _category );
        addCategoryToFavorites( request );
        addCategoryToDemandTypes( request );
        addInfo( INFO_CATEGORY_CREATED, getLocale( ) );

        return redirectView( request, VIEW_MANAGE_CATEGORIES );
    }

    /**
     * Binds the favorites checked in the creation form with the new category
     *
     * @param request
     *            The Http Request
     */
    private void addCategoryToFavorites( HttpServletRequest request )
    {
        String [ ] listIdFavorites = request.getParameterValues( PARAMETER_ID_FAVORITE );

        if ( listIdFavorites != null )
        {
            for ( String idFavorite : listIdFavorites )
            {
                Favorite favorite = _favoriteService.findByPrimaryKey( NumberUtils.toInt( idFavorite, -1 ) );

                if ( favorite != null && StringUtils.isEmpty( favorite.getCategoryCode( ) ) )
                {
                    favorite.setCategoryCode( _category.getCode( ) );
                    _favoriteService.update( favorite );
                }
            }
        }
    }

    /**
     * Binds the demand types checked in the creation form with the new category
     *
     * @param request
     *            The Http Request
     */
    private void addCategoryToDemandTypes( HttpServletRequest request )
    {
        String [ ] listIdDemandTypes = request.getParameterValues( PARAMETER_ID_DEMAND_TYPE );

        if ( listIdDemandTypes != null )
        {
            for ( String idDemandType : listIdDemandTypes )
            {
                if ( StringUtils.isNumeric( idDemandType ) )
                {
                    _demandTypeService.getDemandTypeServiceProvider( ).updateDemandType( Integer.parseInt( idDemandType ), _category.getCode( ) );
                }
            }
        }
    }

    /**
     * Manages the removal form of a category whose identifier is in the http request
     *
     * @param request
     *            The Http request
     * @return the html code to confirm
     */
    @View( value = VIEW_CONFIRM_REMOVE_CATEGORY, securityTokenAction = ACTION_REMOVE_CATEGORY )
    public String getConfirmRemoveCategory( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_CATEGORY ), -1 );

        if ( CategoryHome.findByPrimaryKey( nId ) == null )
        {
            return redirect( request, AdminMessageService.getMessageUrl( request, MESSAGE_ERROR_CATEGORY_NOT_FOUND, AdminMessage.TYPE_ERROR ) );
        }

        UrlItem url = new UrlItem( getActionUrl( ACTION_REMOVE_CATEGORY ) );
        url.addParameter( PARAMETER_ID_CATEGORY, nId );

        String strMessageUrl = AdminMessageService.getMessageUrl( request, MESSAGE_CONFIRM_REMOVE_CATEGORY, url.getUrl( ), AdminMessage.TYPE_CONFIRMATION );

        return redirect( request, strMessageUrl );
    }

    /**
     * Handles the removal form of a category: refused while favorites or demand types are bound to it
     *
     * @param request
     *            The Http request
     * @return the jsp URL to display the form to manage categories
     */
    @Action( ACTION_REMOVE_CATEGORY )
    public String doRemoveCategory( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_CATEGORY ), -1 );
        Category category = CategoryHome.findByPrimaryKey( nId );

        if ( category == null )
        {
            return redirect( request, AdminMessageService.getMessageUrl( request, MESSAGE_ERROR_CATEGORY_NOT_FOUND, AdminMessage.TYPE_ERROR ) );
        }

        List<Favorite> listFavorite = _favoriteService.findFavoritesByCategoryCode( category.getCode( ) );
        ReferenceList refDemandTypes = _demandTypeService.getDemandTypeServiceProvider( ).getRefListDemandType( category.getCode( ) );

        if ( listFavorite != null && !listFavorite.isEmpty( ) )
        {
            addError( ERROR_CATEGORY_DELETE_HAS_FAVORITE, getLocale( ) );
        }
        else
            if ( !refDemandTypes.isEmpty( ) )
            {
                addError( ERROR_CATEGORY_DELETE_HAS_DEMAND_TYPE, getLocale( ) );
            }
            else
            {
                removeAllCategorySubscriptions( String.valueOf( nId ) );
                CategoryHome.remove( nId );
                addInfo( INFO_CATEGORY_REMOVED, getLocale( ) );
            }

        return redirectView( request, VIEW_MANAGE_CATEGORIES );
    }

    /**
     * Returns the form to update info about a category, with its favorites and demand types
     *
     * @param request
     *            The Http request
     * @return The HTML form to update info
     */
    @View( value = VIEW_MODIFY_CATEGORY, securityTokenAction = ACTION_MODIFY_CATEGORY )
    public String getModifyCategory( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_CATEGORY ), -1 );

        if ( _category == null || ( _category.getId( ) != nId ) )
        {
            _category = CategoryHome.findByPrimaryKey( nId );
        }

        if ( _category == null )
        {
            return redirect( request, AdminMessageService.getMessageUrl( request, MESSAGE_ERROR_CATEGORY_NOT_FOUND, AdminMessage.TYPE_ERROR ) );
        }

        _models.put( MARK_CATEGORY, _category );
        _models.put( MARK_FAVORITES_WITHOUT_CAT, _favoriteService.getFavoritesWithoutCategory( ) );
        _models.put( MARK_FAVORITES_ASSOCIATED, _favoriteService.findAllActivatedFavoritesByCode( _category.getCode( ) ) );
        _models.put( MARK_DEMAND_TYPES_WITHOUT_CAT, _demandTypeService.getDemandTypeServiceProvider( ).getRefListDemandTypeWithoutCategory( ) );
        _models.put( MARK_DEMAND_TYPES_ASSOCIATED, _demandTypeService.getDemandTypeServiceProvider( ).getRefListDemandType( _category.getCode( ) ) );

        return getPage( PROPERTY_PAGE_TITLE_MODIFY_CATEGORY, TEMPLATE_MODIFY_CATEGORY );
    }

    /**
     * Process the change form of a category
     *
     * @param request
     *            The Http request
     * @return The Jsp URL of the process result
     */
    @Action( ACTION_MODIFY_CATEGORY )
    public String doModifyCategory( HttpServletRequest request )
    {
        if ( _category == null )
        {
            return redirectView( request, VIEW_MANAGE_CATEGORIES );
        }

        populate( _category, request );

        // Check constraints
        if ( !validateBean( _category, VALIDATION_ATTRIBUTES_PREFIX ) )
        {
            return redirect( request, VIEW_MODIFY_CATEGORY, PARAMETER_ID_CATEGORY, _category.getId( ) );
        }

        Category cat = CategoryHome.findByCode( _category.getCode( ) );

        if ( cat != null && cat.getId( ) != _category.getId( ) )
        {
            addError( ERROR_CATEGORY_CODE_ALREADY_EXIST, getLocale( ) );

            return redirect( request, VIEW_MODIFY_CATEGORY, PARAMETER_ID_CATEGORY, _category.getId( ) );
        }

        CategoryHome.update( _category );
        addInfo( INFO_CATEGORY_UPDATED, getLocale( ) );

        return redirectView( request, VIEW_MANAGE_CATEGORIES );
    }

    /**
     * Confirmation of the removal of a favorite from the category
     *
     * @param request
     *            The Http request
     * @return the html code to confirm
     */
    @View( value = VIEW_CONFIRM_REMOVE_ASSOCIATED_FAVORITE, securityTokenAction = ACTION_REMOVE_ASSOCIATED_FAVORITE )
    public String getConfirmRemoveAssociatedFavorite( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_FAVORITE ), -1 );
        UrlItem url = new UrlItem( getActionUrl( ACTION_REMOVE_ASSOCIATED_FAVORITE ) );
        url.addParameter( PARAMETER_ID_FAVORITE, nId );

        String strMessageUrl = AdminMessageService.getMessageUrl( request, MESSAGE_CONFIRM_REMOVE_ASSOCIATED_FAVORITE, url.getUrl( ),
                AdminMessage.TYPE_CONFIRMATION );

        return redirect( request, strMessageUrl );
    }

    /**
     * Removes a favorite from the category
     *
     * @param request
     *            The Http request
     * @return the modification form of the category
     */
    @Action( ACTION_REMOVE_ASSOCIATED_FAVORITE )
    public String doRemoveAssociatedFavorite( HttpServletRequest request )
    {
        Favorite favorite = _favoriteService.findByPrimaryKey( NumberUtils.toInt( request.getParameter( PARAMETER_ID_FAVORITE ), -1 ) );

        if ( favorite != null )
        {
            favorite.setCategoryCode( StringUtils.EMPTY );
            _favoriteService.update( favorite );
            addInfo( INFO_ASSOCIATION_FAVORITE_REMOVED, getLocale( ) );
        }

        return redirectToCategory( request );
    }

    /**
     * Binds a favorite with the category (posted from the modification form of the category, with its token)
     *
     * @param request
     *            The Http request
     * @return the modification form of the category
     */
    @Action( value = ACTION_ASSOCIATE_FAVORITE_CATEGORY, securityTokenAction = ACTION_MODIFY_CATEGORY )
    public String doAssociateFavoriteCategory( HttpServletRequest request )
    {
        Favorite favorite = _favoriteService.findByPrimaryKey( NumberUtils.toInt( request.getParameter( PARAMETER_ID_FAVORITE ), -1 ) );

        if ( _category != null && favorite != null && StringUtils.isEmpty( favorite.getCategoryCode( ) ) )
        {
            favorite.setCategoryCode( _category.getCode( ) );
            _favoriteService.update( favorite );
            addInfo( INFO_ASSOCIATION_FAVORITE_CREATED, getLocale( ) );
        }

        return redirectToCategory( request );
    }

    /**
     * Confirmation of the removal of a demand type from the category
     *
     * @param request
     *            The Http request
     * @return the html code to confirm
     */
    @View( value = VIEW_CONFIRM_REMOVE_ASSOCIATED_DEMAND_TYPE, securityTokenAction = ACTION_REMOVE_ASSOCIATED_DEMAND_TYPE )
    public String getConfirmRemoveAssociatedDemandType( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_DEMAND_TYPE ), -1 );
        UrlItem url = new UrlItem( getActionUrl( ACTION_REMOVE_ASSOCIATED_DEMAND_TYPE ) );
        url.addParameter( PARAMETER_ID_DEMAND_TYPE, nId );

        String strMessageUrl = AdminMessageService.getMessageUrl( request, MESSAGE_CONFIRM_REMOVE_ASSOCIATED_DEMAND_TYPE, url.getUrl( ),
                AdminMessage.TYPE_CONFIRMATION );

        return redirect( request, strMessageUrl );
    }

    /**
     * Removes a demand type from the category
     *
     * @param request
     *            The Http request
     * @return the modification form of the category
     */
    @Action( ACTION_REMOVE_ASSOCIATED_DEMAND_TYPE )
    public String doRemoveAssociatedDemandType( HttpServletRequest request )
    {
        String strId = request.getParameter( PARAMETER_ID_DEMAND_TYPE );

        if ( StringUtils.isNumeric( strId ) )
        {
            _demandTypeService.getDemandTypeServiceProvider( ).updateDemandType( Integer.parseInt( strId ), StringUtils.EMPTY );
            addInfo( INFO_ASSOCIATION_DEMAND_TYPE_REMOVED, getLocale( ) );
        }

        return redirectToCategory( request );
    }

    /**
     * Binds a demand type with the category (posted from the modification form of the category, with its token)
     *
     * @param request
     *            The Http request
     * @return the modification form of the category
     */
    @Action( value = ACTION_ASSOCIATE_DEMAND_TYPE_CATEGORY, securityTokenAction = ACTION_MODIFY_CATEGORY )
    public String doAssociateDemandTypeCategory( HttpServletRequest request )
    {
        String strId = request.getParameter( PARAMETER_ID_DEMAND_TYPE );

        if ( _category != null && StringUtils.isNumeric( strId ) )
        {
            _demandTypeService.getDemandTypeServiceProvider( ).updateDemandType( Integer.parseInt( strId ), _category.getCode( ) );
            addInfo( INFO_ASSOCIATION_DEMAND_TYPE_CREATED, getLocale( ) );
        }

        return redirectToCategory( request );
    }

    /**
     * Back to the modification form of the category of the session
     *
     * @param request
     *            The Http request
     * @return the redirection
     */
    private String redirectToCategory( HttpServletRequest request )
    {
        if ( _category == null )
        {
            return redirectView( request, VIEW_MANAGE_CATEGORIES );
        }

        return redirect( request, VIEW_MODIFY_CATEGORY, PARAMETER_ID_CATEGORY, _category.getId( ) );
    }

    /**
     * Removes the subscriptions of the users to a category
     *
     * @param strId
     *            the category
     */
    private void removeAllCategorySubscriptions( String strId )
    {
        SubscriptionFilter sFilter = new SubscriptionFilter( );
        sFilter.setIdSubscribedResource( strId );
        sFilter.setSubscriptionProvider( _categoriesSubscriptionProvider.getProviderName( ) );

        for ( Subscription sub : _subscriptionService.findByFilter( sFilter ) )
        {
            _subscriptionService.removeSubscription( sub, false );
        }
    }
}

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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.Category;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.CategoryHome;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.Favorite;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.FavoriteHome;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoriteService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.provider.ProviderFavoriteService;
import fr.paris.lutece.portal.service.file.FileServiceException;
import fr.paris.lutece.portal.service.file.IFileStoreServiceProvider;
import fr.paris.lutece.portal.service.fileimage.FileImagePublicService;
import fr.paris.lutece.portal.service.message.AdminMessage;
import fr.paris.lutece.portal.service.message.AdminMessageService;
import fr.paris.lutece.portal.service.upload.MultipartItem;
import fr.paris.lutece.portal.service.util.AppLogService;
import fr.paris.lutece.portal.util.mvc.admin.MVCAdminJspBean;
import fr.paris.lutece.portal.util.mvc.admin.annotations.Controller;
import fr.paris.lutece.portal.util.mvc.commons.annotations.Action;
import fr.paris.lutece.portal.util.mvc.commons.annotations.View;
import fr.paris.lutece.portal.web.cdi.mvc.Models;
import fr.paris.lutece.portal.web.upload.MultipartHttpServletRequest;
import fr.paris.lutece.portal.web.util.IPager;
import fr.paris.lutece.portal.web.util.Pager;
import fr.paris.lutece.util.ReferenceList;
import fr.paris.lutece.util.url.UrlItem;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * This class provides the user interface to manage Favorite features ( manage, create, modify, remove, import )
 */
@SessionScoped
@Named
@Controller( controllerJsp = "ManageFavorites.jsp", controllerPath = "jsp/admin/plugins/mydashboard/modules/favorites/", right = FavoriteJspBean.RIGHT_MANAGEFAVORITES, securityTokenEnabled = true )
public class FavoriteJspBean extends MVCAdminJspBean
{
    /** Right */
    public static final String RIGHT_MANAGEFAVORITES = "FAVORITES_MANAGEMENT";

    private static final long serialVersionUID = 1L;

    // Templates
    private static final String TEMPLATE_MANAGE_FAVORITES = "/admin/plugins/mydashboard/modules/favorites/manage_favorites.html";
    private static final String TEMPLATE_CREATE_FAVORITE = "/admin/plugins/mydashboard/modules/favorites/create_favorite.html";
    private static final String TEMPLATE_MODIFY_FAVORITE = "/admin/plugins/mydashboard/modules/favorites/modify_favorite.html";
    private static final String TEMPLATE_IMPORT_FAVORITES = "/admin/plugins/mydashboard/modules/favorites/import_favorites.html";

    // Parameters
    private static final String PARAMETER_ID_FAVORITE = "id";
    private static final String PARAMETER_IMPORT_FAVORITES = "import_favorites";
    private static final String PARAMETER_CATEGORY_FILTER = "categoryFilter";
    private static final String PARAMETER_PICTOGRAMME = "pictogramme";
    private static final String PARAMETER_DELETE_PICTOGRAMME = "delete_pictogramme";

    // Properties for page titles
    private static final String PROPERTY_PAGE_TITLE_MANAGE_FAVORITES = "module.mydashboard.favorites.manage_favorites.pageTitle";
    private static final String PROPERTY_PAGE_TITLE_MODIFY_FAVORITE = "module.mydashboard.favorites.modify_favorite.pageTitle";
    private static final String PROPERTY_PAGE_TITLE_CREATE_FAVORITE = "module.mydashboard.favorites.create_favorite.pageTitle";

    // Properties
    private static final String PROPERTY_DEFAULT_LIST_ITEM_PER_PAGE = "favorites.listItems.itemsPerPage";

    // Markers
    private static final String MARK_FAVORITE_LIST = "favorite_list";
    private static final String MARK_FAVORITE = "favorite";
    private static final String MARK_IMPORT_FAVORITES = "import_favorites";
    private static final String MARK_CATEGORY_LIST = "category_list";
    private static final String MARK_CATEGORY_FILTER = "categoryFilter";

    private static final String JSP_MANAGE_FAVORITES = "jsp/admin/plugins/mydashboard/modules/favorites/ManageFavorites.jsp";

    // Messages
    private static final String MESSAGE_CONFIRM_REMOVE_FAVORITE = "module.mydashboard.favorites.message.confirmRemoveFavorite";
    private static final String MESSAGE_ERROR_FAVORITE_NOT_FOUND = "module.mydashboard.favorites.message.error.favoriteNotFound";

    // Validations
    private static final String VALIDATION_ATTRIBUTES_PREFIX = "module.mydashboard.favorites.model.entity.favorite.attribute.";

    // Views
    private static final String VIEW_MANAGE_FAVORITES = "manageFavorites";
    private static final String VIEW_CREATE_FAVORITE = "createFavorite";
    private static final String VIEW_MODIFY_FAVORITE = "modifyFavorite";
    private static final String VIEW_IMPORT_FAVORITES = "importFavorites";
    private static final String VIEW_CONFIRM_REMOVE_FAVORITE = "confirmRemoveFavorite";

    // Actions
    private static final String ACTION_CREATE_FAVORITE = "createFavorite";
    private static final String ACTION_MODIFY_FAVORITE = "modifyFavorite";
    private static final String ACTION_REMOVE_FAVORITE = "removeFavorite";
    private static final String ACTION_TOGGLE_ACTIVATION_FAVORITE = "toggleActivationFavorite";
    private static final String ACTION_IMPORT_FAVORITES = "importFavorites";

    // Infos
    private static final String INFO_FAVORITE_CREATED = "module.mydashboard.favorites.info.favorite.created";
    private static final String INFO_FAVORITE_UPDATED = "module.mydashboard.favorites.info.favorite.updated";
    private static final String INFO_FAVORITE_REMOVED = "module.mydashboard.favorites.info.favorite.removed";

    // Separators
    private static final String SEPARATOR_IDENTIFIER = "_";

    // Constants
    private static final String CONSTANT_EMPTY = "empty";
    private static final String CONSTANT_NO_CATEGORY = "-1";

    @Inject
    private Models _models;

    @Inject
    private FavoriteService _favoriteService;

    @Inject
    private FileImagePublicService _fileImagePublicService;

    /** The store FileImagePublicService saves the pictograms in */
    @Inject
    @Named( "defaultDatabaseFileStoreProvider" )
    private IFileStoreServiceProvider _fileStoreProvider;

    @Inject
    @Pager( listBookmark = MARK_FAVORITE_LIST, defaultItemsPerPage = PROPERTY_DEFAULT_LIST_ITEM_PER_PAGE, baseUrl = JSP_MANAGE_FAVORITES )
    private IPager<Favorite, Favorite> _pager;

    // Session variable to store working values
    private Favorite _favorite;

    /**
     * Build the Manage View
     *
     * @param request
     *            The HTTP request
     * @return The page
     */
    @View( value = VIEW_MANAGE_FAVORITES, defaultView = true, securityTokenAction = ACTION_TOGGLE_ACTIVATION_FAVORITE )
    public String getManageFavorites( HttpServletRequest request )
    {
        _favorite = null;

        List<Favorite> listFavorites = FavoriteHome.getFavoritesList( );
        String strCategoryFilter = request.getParameter( PARAMETER_CATEGORY_FILTER );

        if ( StringUtils.isNotEmpty( strCategoryFilter ) && !strCategoryFilter.equals( CONSTANT_EMPTY ) && !strCategoryFilter.equals( CONSTANT_NO_CATEGORY ) )
        {
            listFavorites = listFavorites.stream( ).filter( f -> f.getCategoryCode( ) != null && f.getCategoryCode( ).equalsIgnoreCase( strCategoryFilter ) )
                    .collect( Collectors.toList( ) );
        }
        else
            if ( StringUtils.isNotEmpty( strCategoryFilter ) && strCategoryFilter.equals( CONSTANT_EMPTY ) )
            {
                listFavorites = listFavorites.stream( ).filter( f -> StringUtils.isEmpty( f.getCategoryCode( ) ) ).collect( Collectors.toList( ) );
            }

        _pager.withListItem( listFavorites ).populateModels( request, _models, getLocale( ) );
        _models.put( MARK_CATEGORY_LIST, getCategoryList( false ) );
        _models.put( MARK_CATEGORY_FILTER, strCategoryFilter );

        return getPage( PROPERTY_PAGE_TITLE_MANAGE_FAVORITES, TEMPLATE_MANAGE_FAVORITES );
    }

    /**
     * Returns the form to create a favorite
     *
     * @param request
     *            The Http request
     * @return the html code of the favorite form
     */
    @View( value = VIEW_CREATE_FAVORITE, securityTokenAction = ACTION_CREATE_FAVORITE )
    public String getCreateFavorite( HttpServletRequest request )
    {
        _favorite = ( _favorite != null ) ? _favorite : new Favorite( );

        _models.put( MARK_FAVORITE, _favorite );
        _models.put( MARK_CATEGORY_LIST, getCategoryList( true ) );

        return getPage( PROPERTY_PAGE_TITLE_CREATE_FAVORITE, TEMPLATE_CREATE_FAVORITE );
    }

    /**
     * Process the data capture form of a new favorite
     *
     * @param request
     *            The Http Request
     * @return The Jsp URL of the process result
     */
    @Action( ACTION_CREATE_FAVORITE )
    public String doCreateFavorite( HttpServletRequest request )
    {
        if ( _favorite == null )
        {
            _favorite = new Favorite( );
        }

        populate( _favorite, request );
        clearNoCategory( _favorite );

        // Check constraints
        if ( !validateBean( _favorite, VALIDATION_ATTRIBUTES_PREFIX ) )
        {
            return redirectView( request, VIEW_CREATE_FAVORITE );
        }

        MultipartItem pictogramme = getUploadedPictogramme( request );

        if ( pictogramme != null )
        {
            _favorite.setPictogramme( _fileImagePublicService.addImageResource( pictogramme ) );
        }

        FavoriteHome.create( _favorite );
        addInfo( INFO_FAVORITE_CREATED, getLocale( ) );

        return redirectView( request, VIEW_MANAGE_FAVORITES );
    }

    /**
     * Manages the removal form of a favorite whose identifier is in the http request
     *
     * @param request
     *            The Http request
     * @return the html code to confirm
     */
    @View( value = VIEW_CONFIRM_REMOVE_FAVORITE, securityTokenAction = ACTION_REMOVE_FAVORITE )
    public String getConfirmRemoveFavorite( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_FAVORITE ), -1 );

        if ( FavoriteHome.findByPrimaryKey( nId ) == null )
        {
            return redirect( request, AdminMessageService.getMessageUrl( request, MESSAGE_ERROR_FAVORITE_NOT_FOUND, AdminMessage.TYPE_ERROR ) );
        }

        UrlItem url = new UrlItem( getActionUrl( ACTION_REMOVE_FAVORITE ) );
        url.addParameter( PARAMETER_ID_FAVORITE, nId );

        String strMessageUrl = AdminMessageService.getMessageUrl( request, MESSAGE_CONFIRM_REMOVE_FAVORITE, url.getUrl( ), AdminMessage.TYPE_CONFIRMATION );

        return redirect( request, strMessageUrl );
    }

    /**
     * Handles the removal form of a favorite
     *
     * @param request
     *            The Http request
     * @return the jsp URL to display the form to manage favorites
     */
    @Action( ACTION_REMOVE_FAVORITE )
    public String doRemoveFavorite( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_FAVORITE ), -1 );
        Favorite favorite = FavoriteHome.findByPrimaryKey( nId );

        if ( favorite == null )
        {
            return redirect( request, AdminMessageService.getMessageUrl( request, MESSAGE_ERROR_FAVORITE_NOT_FOUND, AdminMessage.TYPE_ERROR ) );
        }

        deletePictogramme( favorite.getPictogramme( ) );
        _favoriteService.removeFavorite( nId );
        addInfo( INFO_FAVORITE_REMOVED, getLocale( ) );

        return redirectView( request, VIEW_MANAGE_FAVORITES );
    }

    /**
     * Returns the form to update info about a favorite
     *
     * @param request
     *            The Http request
     * @return The HTML form to update info
     */
    @View( value = VIEW_MODIFY_FAVORITE, securityTokenAction = ACTION_MODIFY_FAVORITE )
    public String getModifyFavorite( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_FAVORITE ), -1 );

        if ( _favorite == null || ( _favorite.getId( ) != nId ) )
        {
            _favorite = FavoriteHome.findByPrimaryKey( nId );
        }

        if ( _favorite == null )
        {
            return redirect( request, AdminMessageService.getMessageUrl( request, MESSAGE_ERROR_FAVORITE_NOT_FOUND, AdminMessage.TYPE_ERROR ) );
        }

        _models.put( MARK_FAVORITE, _favorite );
        _models.put( MARK_CATEGORY_LIST, getCategoryList( true ) );

        return getPage( PROPERTY_PAGE_TITLE_MODIFY_FAVORITE, TEMPLATE_MODIFY_FAVORITE );
    }

    /**
     * Process the change form of a favorite
     *
     * @param request
     *            The Http request
     * @return The Jsp URL of the process result
     */
    @Action( ACTION_MODIFY_FAVORITE )
    public String doModifyFavorite( HttpServletRequest request )
    {
        if ( _favorite == null )
        {
            return redirectView( request, VIEW_MANAGE_FAVORITES );
        }

        populate( _favorite, request );
        clearNoCategory( _favorite );

        // Check constraints
        if ( !validateBean( _favorite, VALIDATION_ATTRIBUTES_PREFIX ) )
        {
            return redirect( request, VIEW_MODIFY_FAVORITE, PARAMETER_ID_FAVORITE, _favorite.getId( ) );
        }

        // the pictogramme was removed from the file store, or the administrator asked to remove it
        if ( request.getParameter( PARAMETER_DELETE_PICTOGRAMME ) != null )
        {
            deletePictogramme( _favorite.getPictogramme( ) );
            _favorite.setPictogramme( StringUtils.EMPTY );
        }

        MultipartItem pictogramme = getUploadedPictogramme( request );

        if ( pictogramme != null && ( !StringUtils.isNumeric( _favorite.getPictogramme( ) )
                || _fileImagePublicService.getImageResource( Integer.parseInt( _favorite.getPictogramme( ) ) ) == null ) )
        {
            _favorite.setPictogramme( _fileImagePublicService.addImageResource( pictogramme ) );
        }

        FavoriteHome.update( _favorite );
        addInfo( INFO_FAVORITE_UPDATED, getLocale( ) );

        return redirectView( request, VIEW_MANAGE_FAVORITES );
    }

    /**
     * Activates or deactivates a favorite
     *
     * @param request
     *            The Http request
     * @return The Jsp URL of the process result
     */
    @Action( ACTION_TOGGLE_ACTIVATION_FAVORITE )
    public String doToggleActivationFavorite( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_FAVORITE ), -1 );
        Favorite favorite = _favoriteService.findByPrimaryKey( nId );

        if ( favorite == null )
        {
            return redirect( request, AdminMessageService.getMessageUrl( request, MESSAGE_ERROR_FAVORITE_NOT_FOUND, AdminMessage.TYPE_ERROR ) );
        }

        favorite.setIsActivated( !favorite.getIsActivated( ) );
        FavoriteHome.update( favorite );
        addInfo( INFO_FAVORITE_UPDATED, getLocale( ) );

        return redirectView( request, VIEW_MANAGE_FAVORITES );
    }

    /**
     * Returns the list of the favorites the providers offer and that are not imported yet
     *
     * @param request
     *            The Http request
     * @return The page
     */
    @View( value = VIEW_IMPORT_FAVORITES, securityTokenAction = ACTION_IMPORT_FAVORITES )
    public String getImportFavorites( HttpServletRequest request )
    {
        _models.put( MARK_IMPORT_FAVORITES, ProviderFavoriteService.getFavoritesListFromProviderNewRemoteId( ) );

        return getPage( PROPERTY_PAGE_TITLE_MODIFY_FAVORITE, TEMPLATE_IMPORT_FAVORITES );
    }

    /**
     * Imports the favorites checked in the list of the providers
     *
     * @param request
     *            The Http request
     * @return The Jsp URL of the process result
     */
    @Action( ACTION_IMPORT_FAVORITES )
    public String doImportFavorites( HttpServletRequest request )
    {
        String [ ] listImportFavoritesChecked = request.getParameterValues( PARAMETER_IMPORT_FAVORITES );

        if ( listImportFavoritesChecked == null )
        {
            return redirectView( request, VIEW_MANAGE_FAVORITES );
        }

        List<Favorite> listFavoritesToImport = new ArrayList<>( );

        for ( List<Favorite> listFav : ProviderFavoriteService.getFavoritesListFromProvider( ).values( ) )
        {
            for ( Favorite fav : listFav )
            {
                for ( String strFavoriteChecked : listImportFavoritesChecked )
                {
                    if ( ( fav.getProviderName( ) + SEPARATOR_IDENTIFIER + fav.getLabel( ) ).equals( strFavoriteChecked ) )
                    {
                        listFavoritesToImport.add( fav );
                    }
                }
            }
        }

        for ( Favorite fav : listFavoritesToImport )
        {
            FavoriteHome.create( fav );
        }

        return redirectView( request, VIEW_MANAGE_FAVORITES );
    }

    /**
     * The categories
     *
     * @param bAddDashItem
     *            true to add the "no category" item first
     * @return the list
     */
    private ReferenceList getCategoryList( boolean bAddDashItem )
    {
        ReferenceList referenceList = new ReferenceList( );

        if ( bAddDashItem )
        {
            referenceList.addItem( CONSTANT_NO_CATEGORY, "-" );
        }

        for ( Category category : CategoryHome.getCategoriesList( ) )
        {
            referenceList.addItem( category.getCode( ), category.getName( ) );
        }

        return referenceList;
    }

    /**
     * The "no category" item of the form means no category
     *
     * @param favorite
     *            the favorite
     */
    private static void clearNoCategory( Favorite favorite )
    {
        if ( CONSTANT_NO_CATEGORY.equals( favorite.getCategoryCode( ) ) )
        {
            favorite.setCategoryCode( null );
        }
    }

    /**
     * The pictogramme uploaded with the form
     *
     * @param request
     *            The Http request
     * @return the file, null when none was uploaded
     */
    private static MultipartItem getUploadedPictogramme( HttpServletRequest request )
    {
        if ( request instanceof MultipartHttpServletRequest multipartRequest )
        {
            MultipartItem item = multipartRequest.getFile( PARAMETER_PICTOGRAMME );

            if ( item != null && item.getSize( ) > 0 )
            {
                return item;
            }
        }

        return null;
    }

    /**
     * Deletes a pictogramme from the file store
     *
     * @param strPictogramme
     *            the key of the pictogramme
     */
    private void deletePictogramme( String strPictogramme )
    {
        if ( StringUtils.isNumeric( strPictogramme ) )
        {
            try
            {
                _fileStoreProvider.delete( strPictogramme );
            }
            catch( FileServiceException e )
            {
                AppLogService.error( "Unable to delete the pictogramme {}", strPictogramme, e );
            }
        }
    }
}

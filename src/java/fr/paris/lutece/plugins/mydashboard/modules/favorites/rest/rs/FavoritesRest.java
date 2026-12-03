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
package fr.paris.lutece.plugins.mydashboard.modules.favorites.rest.rs;

import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.Favorite;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.FavoriteHome;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoriteService;
import fr.paris.lutece.plugins.rest.service.RestConstants;
import fr.paris.lutece.portal.service.security.LuteceUser;
import fr.paris.lutece.portal.service.security.SecurityService;
import fr.paris.lutece.util.json.ErrorJsonResponse;
import fr.paris.lutece.util.json.JsonResponse;
import fr.paris.lutece.util.json.JsonUtil;

/**
 * 
 * FavoritesRest
 *
 */
@Path( RestConstants.BASE_PATH + Constants.API_PATH )
@ApplicationScoped
public class FavoritesRest
{
    //Properties
    @Inject
    @ConfigProperty( name = "favorites.menu.numberOfFavorites.show", defaultValue = "4" )
    private int _nNumberOfFavorites;

    @Inject
    private FavoriteService _favoriteService;

    
    private final ObjectMapper _mapper;
    
    public FavoritesRest( )
    {
        _mapper = new ObjectMapper( ).configure( DeserializationFeature.UNWRAP_ROOT_VALUE, false )
        .configure( DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false ).configure( SerializationFeature.WRAP_ROOT_VALUE, false );
    }
    
    /**
     * Get last favorites
     * @param request
     * @param nNbFavoritesToShow
     * @return Json
     */
    @GET
    @Path( Constants.PATH_LAST_FAVORITES )
    @Produces ( MediaType.APPLICATION_JSON  )
    public Response getFavorites ( @Context HttpServletRequest request )
    {
        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );
        
        if( user != null )
        {         
            Map<String, Object> jsonResponse = _favoriteService.getLastFavoritesJson( user.getName( ), _nNumberOfFavorites );
            
            return Response.ok( jsonResponse ).build( );
        }
        
        return Response.status( Response.Status.UNAUTHORIZED ).entity( Constants.RESPONSE_UNAUTHORIZED).build( );
    }
    
    /**
     * Get all favorites
     * @param request
     * @param nNbFavoritesToShow
     * @return Json
     */
    @GET
    @Path( Constants.PATH_ALL_FAVORITES )
    @Consumes( MediaType.APPLICATION_JSON )
    @Produces ( MediaType.APPLICATION_JSON  )
    public Response getAllFavorites ( @Context HttpServletRequest request )
    {   
        return Response.status( Response.Status.OK ).entity( JsonUtil.buildJsonResponse( new JsonResponse( FavoriteHome.getFavoritesList( ) ) ) ).build( );
    }
    
    @POST
    @Path( Constants.PATH_ADD_FAVORITE )
    @Consumes( MediaType.APPLICATION_JSON )
    @Produces( MediaType.APPLICATION_JSON )
    public Response addFavorite( String strFavoriteJson, @HeaderParam( Constants.CONSTANT_X_API_KEY ) String strApiKey)
    {
        if( isValidApiKey( strApiKey ) )
        {
            try
            {
                Favorite favorite = _mapper.readValue( strFavoriteJson, Favorite.class );
                
                if ( favorite != null )
                {
                    _favoriteService.create( favorite );
                    
                    return Response.status( Response.Status.CREATED ).entity( JsonUtil.buildJsonResponse( new JsonResponse( favorite ) ) ).build( );
                }
                
                return Response.status( Response.Status.BAD_REQUEST )
                        .entity( JsonUtil.buildJsonResponse( new ErrorJsonResponse( Response.Status.BAD_REQUEST.getReasonPhrase( ) ) ) ).build( );
            } 
            catch ( JsonProcessingException e )
            {
                return Response.status( Response.Status.BAD_REQUEST )
                        .entity( JsonUtil.buildJsonResponse( new ErrorJsonResponse( Response.Status.BAD_REQUEST.getReasonPhrase( ) ) ) ).build( );
            }
        }
        
        return Response.status( Response.Status.UNAUTHORIZED )
                .entity( JsonUtil.buildJsonResponse( new ErrorJsonResponse( Constants.API_KEY_ERROR ) ) )
                .build( );
    }
    
    @DELETE
    @Path( Constants.PATH_REMOVE_FAVORITE )
    @Produces( MediaType.APPLICATION_JSON )
    public Response removeFavorite( @PathParam( Constants.PARAMETER_ID ) Integer id, @HeaderParam( Constants.CONSTANT_X_API_KEY ) String strApiKey )
    {
        if( isValidApiKey( strApiKey ) )
        {
            Favorite favorite = _favoriteService.findByPrimaryKey( id );
            
            if ( favorite != null )
            {
                // removeFavorite removes the subscriptions to the favorite too
                _favoriteService.removeFavorite( id );
                
                return Response.status( Response.Status.OK ).build( );
            }
            
            return Response.status( Response.Status.NOT_FOUND ).build( );
        }
        
        return Response.status( Response.Status.UNAUTHORIZED )
                .entity( JsonUtil.buildJsonResponse( new ErrorJsonResponse( Constants.API_KEY_ERROR ) ) )
                .build( );
    }

    /**
     * Checks the API key of a request (an empty key in the configuration accepts no request)
     *
     * @param strApiKey
     *            the key of the request
     * @return true when it is the configured key
     */
    private static boolean isValidApiKey( String strApiKey )
    {
        return StringUtils.isNotEmpty( Constants.PROPERTY_REST_API_KEY ) && Constants.PROPERTY_REST_API_KEY.equals( strApiKey );
    }
}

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.paris.lutece.plugins.mydashboard.modules.favorites.business.Favorite;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.CategoriesSubscriptionProviderService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoriteService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.FavoritesSubscriptionProviderService;
import fr.paris.lutece.plugins.mydashboard.modules.favorites.service.provider.DemandTypeService;
import fr.paris.lutece.test.LuteceTestCase;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

/**
 * The CDI beans that replace the v7 Spring context and singletons, the JSON answer of the AJAX actions and the URL
 * constraint of a favorite
 */
public class FavoritesBeansTest extends LuteceTestCase
{
    @Inject
    private FavoriteService _favoriteService;

    @Inject
    private DemandTypeService _demandTypeService;

    @Inject
    private FavoritesSubscriptionProviderService _favoritesProvider;

    @Inject
    private CategoriesSubscriptionProviderService _categoriesProvider;

    @Inject
    @Named( MyDashboardFavoritesComponent.DASHBOARD_COMPONENT_ID )
    private MyDashboardFavoritesComponent _favoritesComponent;

    @Inject
    @Named( MyDashboardCategoriesComponent.DASHBOARD_COMPONENT_ID )
    private MyDashboardCategoriesComponent _categoriesComponent;

    @Inject
    @Named( MyDashboardListFavoritesComponent.DASHBOARD_COMPONENT_ID )
    private MyDashboardListFavoritesComponent _listComponent;

    @Test
    public void testBeansAreInjected( )
    {
        assertTrue( _favoriteService != null && _demandTypeService != null );
        assertEquals( "FAVORITES_PROVIDER", _favoritesProvider.getProviderName( ) );
        assertEquals( "FAVORITE_CATEGORIES_PROVIDER", _categoriesProvider.getProviderName( ) );
    }

    @Test
    public void testComponentsKeepTheirV7Ids( )
    {
        assertEquals( "mydashboard.myDashboardComponentFavorite", _favoritesComponent.getComponentId( ) );
        assertEquals( "mydashboard.myDashboardComponentFavoriteCategories", _categoriesComponent.getComponentId( ) );
        assertEquals( "mydashboard.myDashboardComponentListFavorites", _listComponent.getComponentId( ) );
    }

    @Test
    public void testAjaxAnswerCarriesTheNextToken( ) throws Exception
    {
        JsonNode json = new ObjectMapper( ).readTree( AjaxActionResponse.build( false, "favorite exist or not found id: \"1\"", "next-token" ) );

        assertEquals( "false", json.get( "success" ).asText( ), "the v7 field is a string" );
        assertEquals( "favorite exist or not found id: \"1\"", json.get( "message" ).asText( ), "the message is escaped, not concatenated" );
        assertEquals( "next-token", json.get( AjaxActionResponse.FIELD_TOKEN ).asText( ) );
        assertFalse( new ObjectMapper( ).readTree( AjaxActionResponse.build( true, null, null ) ).has( "message" ) );
    }

    @Test
    public void testUrlOfAFavoriteIsAbsolute( )
    {
        Validator validator = Validation.buildDefaultValidatorFactory( ).getValidator( );
        Favorite favorite = new Favorite( );
        favorite.setLabel( "label" );

        favorite.setUrl( "https://www.paris.fr/demarches" );
        assertTrue( validator.validateProperty( favorite, "_strUrl" ).isEmpty( ) );

        favorite.setUrl( "not an url" );
        Set<ConstraintViolation<Favorite>> violations = validator.validateProperty( favorite, "_strUrl" );
        assertEquals( 1, violations.size( ), "a relative or malformed URL is refused, as the @URL constraint of v7 did" );
    }
}

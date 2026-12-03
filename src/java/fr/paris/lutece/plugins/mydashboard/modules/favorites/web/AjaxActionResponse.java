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

import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.paris.lutece.portal.service.util.AppLogService;

/**
 * The JSON answer of the AJAX actions of the dashboard components: the v7 fields (success, message) and the security
 * token of the next call of the same action (a token is consumed by each call)
 */
public final class AjaxActionResponse
{
    /** JSON field of the next token */
    public static final String FIELD_TOKEN = "token";

    private static final String FIELD_SUCCESS = "success";
    private static final String FIELD_MESSAGE = "message";
    private static final ObjectMapper MAPPER = new ObjectMapper( );

    private AjaxActionResponse( )
    {
    }

    /**
     * Builds the JSON of an action answer
     *
     * @param bSuccess
     *            the result
     * @param strMessage
     *            the message, may be null
     * @param strNextToken
     *            the token of the next call of the action, may be null
     * @return the JSON
     */
    public static String build( boolean bSuccess, String strMessage, String strNextToken )
    {
        Map<String, Object> map = new LinkedHashMap<>( );
        map.put( FIELD_SUCCESS, String.valueOf( bSuccess ) );

        if ( strMessage != null )
        {
            map.put( FIELD_MESSAGE, strMessage );
        }

        if ( strNextToken != null )
        {
            map.put( FIELD_TOKEN, strNextToken );
        }

        return toJson( map );
    }

    /**
     * Serializes a map
     *
     * @param map
     *            the map
     * @return the JSON
     */
    public static String toJson( Map<String, Object> map )
    {
        try
        {
            return MAPPER.writeValueAsString( map );
        }
        catch( JsonProcessingException e )
        {
            AppLogService.error( "Unable to write the JSON answer", e );
            return "{\"" + FIELD_SUCCESS + "\":\"false\"}";
        }
    }
}

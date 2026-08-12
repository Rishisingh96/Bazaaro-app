package com.rishi.service;

import com.rishi.domain.Album;
import com.rishi.response.AlbumPriceResponse;

import java.util.List;

public interface AlbumService {
    List<Album> getAllAlbums();
    Album getAlbumById(Long id) throws Exception;
    Album findAlbumByType(String type) throws Exception;
    AlbumPriceResponse calculateAlbumPrice(Long albumId, Integer totalImages) throws Exception;
    Album createAlbum(Album album);
    Album updateAlbum(Long id, Album album) throws Exception;
    void deleteAlbum(Long id) throws Exception;
}
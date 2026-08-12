package com.rishi.service.impl;

import com.rishi.domain.Album;
import com.rishi.exceptions.AlbumException;
import com.rishi.repository.AlbumRepository;
import com.rishi.response.AlbumPriceResponse;
import com.rishi.service.AlbumService;
import com.rishi.utils.AlbumCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlbumServiceImpl implements AlbumService {

    private final AlbumRepository albumRepository;
    private final AlbumCalculator albumCalculator;

    @Override
    public List<Album> getAllAlbums() {
        return albumRepository.findAll();
    }

    @Override
    public Album getAlbumById(Long id) throws Exception {
        return albumRepository.findById(id)
                .orElseThrow(() -> new AlbumException("Album not found with id: " + id));
    }

    @Override
    public Album findAlbumByType(String type) throws Exception {
        return albumRepository.findByTypeIgnoreCase(type)
                .orElseThrow(() -> new AlbumException("Album not found with type: " + type));
    }

    @Override
    public AlbumPriceResponse calculateAlbumPrice(Long albumId, Integer totalImages) throws Exception {
        Album album = getAlbumById(albumId);

        if (totalImages == null || totalImages < 0) {
            throw new AlbumException("Invalid total images count");
        }

        return albumCalculator.calculateSheetsAndPrice(
                album.getName(),
                totalImages,
                album.getImagesPerSheet(),
                album.getPricePerSheet()
        );
    }

    @Override
    public Album createAlbum(Album album) {
        return albumRepository.save(album);
    }

    @Override
    public Album updateAlbum(Long id, Album album) throws Exception {
        Album existingAlbum = getAlbumById(id);

        existingAlbum.setName(album.getName());
        existingAlbum.setType(album.getType());
        existingAlbum.setDescription(album.getDescription());
        existingAlbum.setImagesPerSheet(album.getImagesPerSheet());
        existingAlbum.setPricePerSheet(album.getPricePerSheet());
        existingAlbum.setIsRecommended(album.getIsRecommended());
        existingAlbum.setSampleImages(album.getSampleImages());

        return albumRepository.save(existingAlbum);
    }

    @Override
    public void deleteAlbum(Long id) throws Exception {
        Album album = getAlbumById(id);
        albumRepository.delete(album);
    }
}
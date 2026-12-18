package com.ridehailing.service;
import com.ridehailing.model.user.*;
import java.util.*;
public final class RatingService {public List<Captain> leaderboard(List<Captain> c){return c.stream().sorted(Comparator.comparingDouble(Captain::getAverageRating).reversed().thenComparing(Comparator.comparingInt(Captain::ratingCount).reversed())).toList();}public List<Captain> flaggedCaptains(List<Captain> c){return c.stream().filter(x->x.ratingCount()>=5&&x.getAverageRating()<4).toList();}}

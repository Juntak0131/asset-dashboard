package com.dongyang.assetmanager.entity;

// 자산의 종류(분류). 컴퓨팅 자산을 대분류로 나눈 것.
// SERVER  : 서버
// LAPTOP  : 노트북/PC
// MONITOR : 모니터
// NETWORK : 네트워크 장비(스위치/공유기 등)
public enum AssetType {
    SERVER, LAPTOP, MONITOR, NETWORK;
}
